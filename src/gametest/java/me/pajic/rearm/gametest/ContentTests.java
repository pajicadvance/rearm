package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.CripplingThrowAbility;
import me.pajic.rearm.damagesource.ReArmDamageTypes;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import me.pajic.rearm.item.ReArmItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;
import java.util.Map;

public class ContentTests {

	@GameTest
	public void itemsEffectsAndEntitiesAreRegistered(GameTestHelper helper) {
		for (String id : List.of("netherite_bow", "netherite_crossbow", "netherite_shield")) {
			helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ReArm.id(id)), "Item " + id + " should be registered");
		}
		for (String id : List.of("backstep_effect", "bleeding", "dragon_breath")) {
			helper.assertTrue(BuiltInRegistries.MOB_EFFECT.containsKey(ReArm.id(id)), "Effect " + id + " should be registered");
		}
		helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.getKey(CripplingThrowAbility.AXE).equals(ReArm.id("axe")), "Thrown axe entity should be registered");
		helper.succeed();
	}

	@GameTest
	public void datapackEntriesAreLoaded(GameTestHelper helper) {
		List<ResourceKey<Enchantment>> enchantments = List.of(
				ReArmEnchantments.QUICKSTEP,
				ReArmEnchantments.CRIPPLING_THROW,
				ReArmEnchantments.BASH,
				ResourceKey.create(Registries.ENCHANTMENT, ReArm.id("magic_protection"))
		);
		for (ResourceKey<Enchantment> key : enchantments) {
			helper.assertTrue(
					helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key).isPresent(),
					"Enchantment " + key + " should be loaded"
			);
		}
		helper.assertTrue(
				helper.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(ReArmDamageTypes.MULTISHOT_ARROW).isPresent(),
				"Multishot arrow damage type should be loaded"
		);
		for (String recipe : List.of("netherite_bow_smithing", "netherite_crossbow_smithing", "netherite_shield_smithing")) {
			helper.assertTrue(TestUtil.hasRecipe(helper, ReArm.id(recipe)), "Recipe " + recipe + " should be loaded");
		}
		helper.succeed();
	}

	@GameTest
	public void netheriteVariantsAreUpgrades(GameTestHelper helper) {
		Map<Item, Item> upgrades = Map.of(
				Items.BOW, ReArmItems.NETHERITE_BOW,
				Items.CROSSBOW, ReArmItems.NETHERITE_CROSSBOW,
				Items.SHIELD, ReArmItems.NETHERITE_SHIELD
		);
		upgrades.forEach((base, upgrade) -> {
			ItemStack baseStack = new ItemStack(base);
			ItemStack upgradeStack = new ItemStack(upgrade);
			helper.assertTrue(upgradeStack.getMaxDamage() > baseStack.getMaxDamage(), upgrade + " should be more durable than " + base);
			helper.assertTrue(TestUtil.isFireResistant(upgradeStack), upgrade + " should be fire resistant");
		});
		helper.succeed();
	}

	@GameTest
	public void netheriteShieldsCanBeTrimmed(GameTestHelper helper) {
		ItemStack trimmed = TestUtil.smith(
				helper,
				Identifier.withDefaultNamespace("sentry_armor_trim_smithing_template_smithing_trim"),
				new ItemStack(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE),
				new ItemStack(ReArmItems.NETHERITE_SHIELD),
				new ItemStack(Items.GOLD_INGOT)
		);
		helper.assertTrue(trimmed.is(ReArmItems.NETHERITE_SHIELD), "A netherite shield should be trimmable in the smithing table");
		helper.assertTrue(trimmed.get(DataComponents.TRIM) != null, "The trimmed netherite shield should have a trim");
		helper.succeed();
	}
}
