package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class EnchantmentTests {

	private static void assertSupports(GameTestHelper helper, ResourceKey<Enchantment> key, Item item, boolean expected) {
		boolean supported = TestUtil.enchantment(helper, key).value().canEnchant(new ItemStack(item));
		helper.assertTrue(supported == expected, key + (expected ? " should" : " shouldn't") + " be applicable to " + item);
	}

	@GameTest
	public void enchantmentApplicabilityIsChanged(GameTestHelper helper) {
		assertSupports(helper, Enchantments.MULTISHOT, Items.BOW, true);
		assertSupports(helper, Enchantments.MULTISHOT, Items.CROSSBOW, false);
		assertSupports(helper, Enchantments.POWER, Items.CROSSBOW, true);
		assertSupports(helper, Enchantments.INFINITY, Items.CROSSBOW, true);
		assertSupports(helper, Enchantments.LOOTING, Items.IRON_AXE, true);
		assertSupports(helper, Enchantments.KNOCKBACK, Items.IRON_AXE, true);
		assertSupports(helper, Enchantments.KNOCKBACK, Items.IRON_SWORD, false);
		assertSupports(helper, ReArmEnchantments.QUICKSTEP, Items.BOW, true);
		assertSupports(helper, ReArmEnchantments.CRIPPLING_THROW, Items.IRON_AXE, true);
		assertSupports(helper, ReArmEnchantments.BASH, Items.SHIELD, true);
		helper.succeed();
	}

	@GameTest
	public void multishotHasMoreLevels(GameTestHelper helper) {
		Enchantment multishot = TestUtil.enchantment(helper, Enchantments.MULTISHOT).value();
		helper.assertTrue(
				multishot.getMaxLevel() == ReArm.CONFIG.bow.maxMultishotLevel.get(),
				"Multishot max level should be " + ReArm.CONFIG.bow.maxMultishotLevel.get() + " but was " + multishot.getMaxLevel()
		);
		helper.succeed();
	}

	@GameTest
	public void protectionEnchantmentsCanBeCombined(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity stand = helper.spawn(ARMOR_STAND, new Vec3(2.5, 1, 2.5));
		stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_CHESTPLATE));
		MinecraftServer server = helper.getLevel().getServer();
		CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
		for (String enchantment : new String[]{"protection", "fire_protection", "blast_protection"}) {
			server.getCommands().performPrefixedCommand(source, "enchant " + stand.getStringUUID() + " minecraft:" + enchantment + " 4");
		}
		ItemEnchantments enchantments = stand.getMainHandItem().getEnchantments();
		int max = ReArm.CONFIG.protection.maxProtectionEnchantments.get();
		helper.assertTrue(enchantments.getLevel(TestUtil.enchantment(helper, Enchantments.PROTECTION)) == 4, "Protection should be applied");
		helper.assertTrue(enchantments.getLevel(TestUtil.enchantment(helper, Enchantments.FIRE_PROTECTION)) == 4, "Fire Protection should be combinable with Protection");
		helper.assertTrue(
				enchantments.keySet().size() == max,
				"At most " + max + " protection enchantments should be combinable, got " + enchantments.keySet().size()
		);
		helper.succeed();
	}

	@GameTest
	public void protectionEnchantmentsAreSpecialized(GameTestHelper helper) {
		TestUtil.floor(helper);
		DamageSources sources = helper.getLevel().damageSources();
		LivingEntity melee = protectedStand(helper, new Vec3(1.5, 1, 1.5), Enchantments.PROTECTION);
		LivingEntity elemental = protectedStand(helper, new Vec3(3.5, 1, 1.5), Enchantments.FIRE_PROTECTION);
		LivingEntity magic = protectedStand(helper, new Vec3(5.5, 1, 1.5), ResourceKey.create(Registries.ENCHANTMENT, ReArm.id("magic_protection")));
		helper.assertTrue(protection(helper, melee, sources.mobAttack(magic)) > 0, "Protection should reduce melee damage");
		helper.assertTrue(protection(helper, melee, sources.explosion(null, null)) == 0, "Protection shouldn't reduce explosion damage");
		helper.assertTrue(protection(helper, melee, sources.magic()) == 0, "Protection shouldn't reduce magic damage");
		helper.assertTrue(protection(helper, elemental, sources.freeze()) > 0, "Fire Protection should reduce freezing damage");
		helper.assertTrue(protection(helper, elemental, sources.lightningBolt()) > 0, "Fire Protection should reduce lightning damage");
		helper.assertTrue(protection(helper, magic, sources.magic()) > 0, "Magic Protection should reduce magic damage");
		helper.assertTrue(protection(helper, magic, sources.wither()) > 0, "Magic Protection should reduce wither damage");
		helper.assertTrue(protection(helper, magic, sources.mobAttack(magic)) == 0, "Magic Protection shouldn't reduce melee damage");
		helper.succeed();
	}

	private static LivingEntity protectedStand(GameTestHelper helper, Vec3 pos, ResourceKey<Enchantment> enchantment) {
		LivingEntity stand = helper.spawn(ARMOR_STAND, pos);
		stand.setItemSlot(EquipmentSlot.CHEST, TestUtil.enchanted(helper, Items.DIAMOND_CHESTPLATE, enchantment, 4));
		return stand;
	}

	private static float protection(GameTestHelper helper, LivingEntity entity, DamageSource source) {
		return EnchantmentHelper.getDamageProtection(helper.getLevel(), entity, source);
	}
}
