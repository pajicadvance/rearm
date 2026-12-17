package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.util.ArmorMaterialHelper;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class ArmorTests {

	private static LivingEntity armoredStand(GameTestHelper helper, Vec3 pos, ItemStack chestplate) {
		LivingEntity stand = helper.spawn(ARMOR_STAND, pos);
		stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
		stand.setItemSlot(EquipmentSlot.CHEST, chestplate);
		stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
		stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
		return stand;
	}

	@GameTest(maxTicks = 40)
	public void diamondArmorIsRebalanced(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity stand = armoredStand(helper, new Vec3(2.5, 1, 2.5), new ItemStack(Items.DIAMOND_CHESTPLATE));
		int total = ReArm.CONFIG.armor.totalArmorOverrides.get().get(Identifier.withDefaultNamespace("diamond"));
		helper.succeedWhen(() -> {
			TestUtil.assertClose(helper, stand.getAttributeValue(Attributes.ARMOR), total, "Diamond armor set defense");
			TestUtil.assertClose(helper, stand.getAttributeValue(Attributes.ARMOR_TOUGHNESS), 0, "Unenchanted diamond armor toughness");
			TestUtil.assertClose(
					helper,
					stand.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),
					4 * ArmorMaterialHelper.calculateKnockbackResist(total),
					"Diamond armor set knockback resistance"
			);
		});
	}

	@GameTest(maxTicks = 40)
	public void protectionEnchantmentsGrantToughness(GameTestHelper helper) {
		TestUtil.floor(helper);
		ItemStack chestplate = TestUtil.enchanted(helper, Items.DIAMOND_CHESTPLATE, Enchantments.PROTECTION, 4);
		ItemStack helmet = TestUtil.enchanted(helper, Items.DIAMOND_HELMET, Enchantments.BLAST_PROTECTION, 2);
		LivingEntity stand = armoredStand(helper, new Vec3(2.5, 1, 2.5), chestplate);
		stand.setItemSlot(EquipmentSlot.HEAD, helmet);
		double expected = 4 * ReArm.CONFIG.armor.toughnessPerEnchantment.get().get("protection") +
				2 * ReArm.CONFIG.armor.toughnessPerEnchantment.get().get("blast_protection");
		helper.succeedWhen(() -> TestUtil.assertClose(helper, stand.getAttributeValue(Attributes.ARMOR_TOUGHNESS), expected, "Toughness from protection enchantments"));
	}

	@GameTest
	public void armorCapIsRaised(GameTestHelper helper) {
		RangedAttribute armor = (RangedAttribute) Attributes.ARMOR.value();
		TestUtil.assertClose(helper, armor.getMaxValue(), 20 * ReArm.CONFIG.armor.armorMultiplier.get(), "Armor attribute cap");
		helper.succeed();
	}

	@GameTest
	public void armorAndToughnessReduceDamage(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity stand = helper.spawn(ARMOR_STAND, new Vec3(2.5, 1, 2.5));
		var source = helper.getLevel().damageSources().generic();
		float withoutToughness = CombatRules.getDamageAfterAbsorb(stand, 10.0F, source, 32.0F, 0.0F);
		float withToughness = CombatRules.getDamageAfterAbsorb(stand, 10.0F, source, 32.0F, 4.0F);
		TestUtil.assertClose(helper, withoutToughness, 6.6F, "Damage after 32 armor");
		helper.assertTrue(withToughness < withoutToughness, "Toughness should reduce damage further");
		helper.assertTrue(CombatRules.getDamageAfterAbsorb(stand, 10.0F, source, 0.0F, 0.0F) == 10.0F, "No armor should not reduce damage");
		helper.succeed();
	}
}
