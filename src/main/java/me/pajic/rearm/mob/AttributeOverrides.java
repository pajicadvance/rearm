package me.pajic.rearm.mob;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.extension.AttributeOverrideHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AttributeOverrides {

	public static final Identifier RELOAD_LISTENER_ID = ReArm.id("attribute_overrides");
	public static final Identifier MODIFIER_ID = ReArm.id("attribute_override");
	public static final String DIRECTORY = "rearm/attribute_override";
	private static final FileToIdConverter CONVERTER = FileToIdConverter.json(DIRECTORY);
	private static final Map<EntityType<?>, Map<Holder<Attribute>, Double>> CACHE = new ConcurrentHashMap<>();
	private static List<Entry> entries = List.of();
	private static int generation;

	public enum HealthMode {
		RESET,
		SCALE,
		CLAMP
	}

	public static void reload(ResourceManager resourceManager) {
		List<Entry> loaded = new ArrayList<>();
		CONVERTER.listMatchingResources(resourceManager).forEach((file, resource) -> {
			Identifier id = CONVERTER.fileToId(file);
			try (Reader reader = resource.openAsReader()) {
				loaded.add(parse(id, GsonHelper.parse(reader)));
			} catch (Exception e) {
				ReArm.LOGGER.error("Couldn't load attribute override {}", id, e);
			}
		});
		entries = List.copyOf(loaded);
		CACHE.clear();
		generation++;
	}

	public static int generation() {
		return generation;
	}

	public static List<Entry> entries() {
		return entries;
	}

	private static Entry parse(Identifier id, JsonObject json) {
		JsonElement entitiesElement = json.get("entities");
		if (entitiesElement == null) throw new JsonParseException("Missing entities");
		List<JsonElement> entityElements = new ArrayList<>();
		if (entitiesElement.isJsonArray()) entitiesElement.getAsJsonArray().forEach(entityElements::add);
		else entityElements.add(entitiesElement);
		Set<Identifier> types = new HashSet<>();
		List<TagKey<EntityType<?>>> tags = new ArrayList<>();
		for (JsonElement element : entityElements) {
			String value = GsonHelper.convertToString(element, "entities");
			if (value.startsWith("#")) {
				tags.add(TagKey.create(Registries.ENTITY_TYPE, Identifier.parse(value.substring(1))));
			} else {
				Identifier typeId = Identifier.parse(value);
				if (BuiltInRegistries.ENTITY_TYPE.containsKey(typeId)) types.add(typeId);
				else ReArm.LOGGER.warn("Unknown entity type {} in attribute override {}", typeId, id);
			}
		}
		Map<Holder<Attribute>, Double> attributes = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> attributeEntry : GsonHelper.getAsJsonObject(json, "attributes").entrySet()) {
			Identifier attributeId = Identifier.parse(attributeEntry.getKey());
			//~ if <26.1 '.get(' -> '.getHolder('
			Optional<Holder.Reference<Attribute>> attribute = BuiltInRegistries.ATTRIBUTE.get(attributeId);
			//? <26.1 {
			/*if (attribute.isEmpty() && attributeId.getNamespace().equals("minecraft")) {
				for (String prefix : List.of("generic.", "player.", "zombie.")) {
					attribute = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId.withPrefix(prefix));
					if (attribute.isPresent()) break;
				}
			}
			*///?}
			if (attribute.isEmpty()) {
				ReArm.LOGGER.warn("Unknown attribute {} in attribute override {}", attributeId, id);
				continue;
			}
			double value = GsonHelper.convertToDouble(attributeEntry.getValue(), attributeEntry.getKey());
			attributes.put(attribute.get(), attribute.get().value().sanitizeValue(value));
		}
		return new Entry(id, Set.copyOf(types), List.copyOf(tags), Map.copyOf(attributes));
	}

	public static Map<Holder<Attribute>, Double> forType(EntityType<?> type) {
		return CACHE.computeIfAbsent(type, t -> {
			Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(t);
			Map<Holder<Attribute>, Double> result = new HashMap<>();
			for (Entry entry : entries) {
				if (entry.matches(t, typeId)) result.putAll(entry.attributes());
			}
			return result.isEmpty() ? Map.of() : Map.copyOf(result);
		});
	}

	public static void tick(LivingEntity entity) {
		if (((AttributeOverrideHolder) entity).rearm$getAttributeOverrideGeneration() != generation) {
			apply(entity, HealthMode.SCALE);
		}
	}

	public static void applyProvisionally(LivingEntity entity) {
		apply(entity, HealthMode.RESET);
		((AttributeOverrideHolder) entity).rearm$setAttributeOverrideGeneration(-1);
	}

	public static void apply(LivingEntity entity, HealthMode healthMode) {
		AttributeOverrideHolder holder = (AttributeOverrideHolder) entity;
		holder.rearm$setAttributeOverrideGeneration(generation);
		Map<Holder<Attribute>, Double> overrides = forType(entity.getType());
		Set<Holder<Attribute>> previous = holder.rearm$getOverriddenAttributes();
		if (overrides.isEmpty() && previous.isEmpty()) return;
		float oldMaxHealth = entity.getMaxHealth();
		for (Holder<Attribute> attribute : previous) {
			if (overrides.containsKey(attribute)) continue;
			AttributeInstance instance = entity.getAttribute(attribute);
			if (instance != null) instance.removeModifier(MODIFIER_ID);
		}
		Set<Holder<Attribute>> applied = new HashSet<>();
		overrides.forEach((attribute, value) -> {
			AttributeInstance instance = entity.getAttribute(attribute);
			if (instance == null) return;
			instance.removeModifier(MODIFIER_ID);
			double amount = value - instance.getBaseValue();
			if (amount != 0) {
				instance.addTransientModifier(new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_VALUE));
			}
			applied.add(attribute);
		});
		holder.rearm$setOverriddenAttributes(applied.isEmpty() ? Set.of() : applied);
		float newMaxHealth = entity.getMaxHealth();
		if (newMaxHealth == oldMaxHealth) return;
		switch (healthMode) {
			case RESET -> entity.setHealth(newMaxHealth);
			case SCALE -> entity.setHealth(oldMaxHealth > 0 ? entity.getHealth() * newMaxHealth / oldMaxHealth : newMaxHealth);
			case CLAMP -> entity.setHealth(entity.getHealth());
		}
	}

	public record Entry(Identifier id, Set<Identifier> types, List<TagKey<EntityType<?>>> tags, Map<Holder<Attribute>, Double> attributes) {

		public boolean matches(EntityType<?> type, Identifier typeId) {
			if (types.contains(typeId)) return true;
			for (TagKey<EntityType<?>> tag : tags) {
				if (type.builtInRegistryHolder().is(tag)) return true;
			}
			return false;
		}
	}
}
