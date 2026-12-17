package me.pajic.rearm.gametest;

import it.unimi.dsi.fastutil.ints.IntList;
import me.pajic.rearm.ReArm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class CrossbowTests {

	@GameTest
	public void crossbowTakesLongerToLoad(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity stand = helper.spawn(ARMOR_STAND, new Vec3(2.5, 1, 2.5));
		int expected = Math.round(ReArm.CONFIG.crossbow.loadTime.get() * 20);
		int actual = CrossbowItem.getChargeDuration(new ItemStack(Items.CROSSBOW), stand);
		helper.assertTrue(actual == expected, "Crossbow charge duration should be " + expected + " ticks, was " + actual);
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void crossbowArrowsDealFixedDamage(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob slowTarget = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(1.5, 1, 6.0));
		Mob fastTarget = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(5.5, 1, 6.0));
		AbstractArrow slow = TestUtil.arrow(helper, new Vec3(1.5, 2.0, 1.5), new ItemStack(Items.CROSSBOW));
		AbstractArrow fast = TestUtil.arrow(helper, new Vec3(5.5, 2.0, 1.5), new ItemStack(Items.CROSSBOW));
		slow.shoot(0, 0, 1, 1.5F, 0.0F);
		fast.shoot(0, 0, 1, 3.15F, 0.0F);
		fast.setCritArrow(true);
		helper.getLevel().addFreshEntity(slow);
		helper.getLevel().addFreshEntity(fast);
		int expected = ReArm.CONFIG.crossbow.fixedArrowDamageAmount.get();
		helper.succeedWhen(() -> {
			TestUtil.assertClose(helper, slowTarget.getMaxHealth() - slowTarget.getHealth(), expected, "Slow crossbow arrow damage");
			TestUtil.assertClose(helper, fastTarget.getMaxHealth() - fastTarget.getHealth(), expected, "Fast critical crossbow arrow damage");
		});
	}

	@GameTest(maxTicks = 40)
	public void piercingIgnoresArmor(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob plainTarget = armoredGolem(helper, new Vec3(1.5, 1, 4.5));
		Mob piercedTarget = armoredGolem(helper, new Vec3(5.5, 1, 4.5));
		helper.runAfterDelay(5, () -> {
			AbstractArrow plain = TestUtil.arrow(helper, new Vec3(1.5, 5, 1.5), new ItemStack(Items.CROSSBOW));
			AbstractArrow pierced = TestUtil.arrow(helper, new Vec3(5.5, 5, 1.5), TestUtil.enchanted(helper, Items.CROSSBOW, Enchantments.PIERCING, 4));
			TestUtil.hurt(helper, plainTarget, helper.getLevel().damageSources().arrow(plain, null), 10.0F);
			TestUtil.hurt(helper, piercedTarget, helper.getLevel().damageSources().arrow(pierced, null), 10.0F);
			float plainDamage = plainTarget.getMaxHealth() - plainTarget.getHealth();
			float piercedDamage = piercedTarget.getMaxHealth() - piercedTarget.getHealth();
			helper.assertTrue(plainDamage > 0 && plainDamage < 10.0F, "Armor should reduce arrow damage");
			helper.assertTrue(piercedDamage > plainDamage, "Piercing should ignore part of the armor (" + piercedDamage + " <= " + plainDamage + ")");
			helper.succeed();
		});
	}

	private static Mob armoredGolem(GameTestHelper helper, Vec3 pos) {
		Mob golem = helper.spawnWithNoFreeWill(IRON_GOLEM, pos);
		golem.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
		golem.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
		golem.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
		golem.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
		return golem;
	}

	@GameTest(maxTicks = 60)
	public void fireworksDealMoreDamage(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob target = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(3.5, 1, 5.5));
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		stack.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(new FireworkExplosion(
				FireworkExplosion.Shape.SMALL_BALL, IntList.of(0xFF0000), IntList.of(), false, false
		))));
		Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2.0, 1.5));
		FireworkRocketEntity rocket = new FireworkRocketEntity(helper.getLevel(), stack, pos.x, pos.y, pos.z, true);
		rocket.shoot(0, 0, 1, 1.0F, 0.0F);
		helper.getLevel().addFreshEntity(rocket);
		helper.succeedWhen(() -> {
			float damage = target.getMaxHealth() - target.getHealth();
			helper.assertTrue(damage > 7.0F, "A one star firework should deal more than the vanilla maximum of 7 damage, dealt " + damage);
		});
	}
}
