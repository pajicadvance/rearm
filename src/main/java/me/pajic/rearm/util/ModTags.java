package me.pajic.rearm.util;

import me.pajic.rearm.ReArm;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class ModTags {

	public static final TagKey<Item> SHIELDS = TagKey.create(
			Registries.ITEM,
			Identifier.fromNamespaceAndPath("c", "tools/shield")
	);

	public static final TagKey<EntityType<?>> HEAVY_HITTERS = entityTypeTag("heavy_hitters");
	public static final TagKey<EntityType<?>> SHIELD_DISABLING_EXPLOSION_SOURCES = entityTypeTag("shield_disabling_explosion_sources");
	public static final TagKey<EntityType<?>> GUARDIAN_BEAM_INTERRUPTING_PROJECTILES = entityTypeTag("guardian_beam_interrupting_projectiles");
	public static final TagKey<EntityType<?>> LIGHTNING_IMMUNE_MOBS = entityTypeTag("lightning_immune_mobs");

	public static boolean is(@Nullable Entity entity, TagKey<EntityType<?>> tag) {
		return entity != null && entity.getType().builtInRegistryHolder().is(tag);
	}

	private static TagKey<EntityType<?>> entityTypeTag(String path) {
		return TagKey.create(Registries.ENTITY_TYPE, ReArm.id(path));
	}
}
