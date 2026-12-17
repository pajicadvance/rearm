package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.BashAbility;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class ShieldTests {

	@GameTest(maxTicks = 220)
	public void bashKnocksBackAndHasSeparateCooldowns(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		ItemStack shield = TestUtil.enchanted(helper, Items.SHIELD, ReArmEnchantments.BASH, 3);
		Mob target = helper.spawnWithNoFreeWill(HUSK, new Vec3(2.5, 1, 3.0));
		TestUtil.block(player, shield);
		BashAbility.handleBash(player);
		helper.assertTrue(target.getDeltaMovement().horizontalDistance() > 0.1, "Bash should knock the target back");
		helper.assertTrue(target.getHealth() < target.getMaxHealth(), "Bash should damage the target");
		helper.assertTrue(!player.isUsingItem(), "Bashing should lower the shield");
		TestUtil.assertCooldownTicks(helper, player, shield, ReArm.CONFIG.shield.bashShieldCooldown.get() * 20, "Shield");
		target.setDeltaMovement(Vec3.ZERO);
		float health = target.getHealth();
		TestUtil.block(player, shield);
		BashAbility.handleBash(player);
		helper.assertTrue(target.getHealth() == health, "Bash shouldn't be usable while on cooldown");
		helper.assertTrue(player.isUsingItem(), "A bash on cooldown shouldn't lower the shield");
		long readyTick = helper.getTick() + ReArm.CONFIG.shield.bashCooldown.get() * 20L;
		helper.runAfterDelay(ReArm.CONFIG.shield.bashCooldown.get() * 20L + 1, () -> {
			helper.assertTrue(helper.getTick() >= readyTick, "Waited for the bash cooldown");
			TestUtil.block(player, shield);
			BashAbility.handleBash(player);
			helper.assertTrue(target.getHealth() < health, "Bash should be usable again after its cooldown");
			TestUtil.removePlayer(helper, player);
			helper.succeed();
		});
	}

	@GameTest
	public void creeperExplosionsDisableShields(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer creeperTarget = TestUtil.player(helper, 1.5, 1, 1.5, 0.0F);
		ServerPlayer huskTarget = TestUtil.player(helper, 5.5, 1, 1.5, 0.0F);
		ItemStack creeperShield = new ItemStack(Items.SHIELD);
		ItemStack huskShield = new ItemStack(Items.SHIELD);
		TestUtil.block(creeperTarget, creeperShield);
		TestUtil.block(huskTarget, huskShield);
		Mob creeper = helper.spawnWithNoFreeWill(CREEPER, new Vec3(1.5, 1, 3.5));
		Mob husk = helper.spawnWithNoFreeWill(HUSK, new Vec3(5.5, 1, 3.5));
		helper.getLevel().explode(creeper, creeper.getX(), creeper.getY(), creeper.getZ(), 2.0F, Level.ExplosionInteraction.NONE);
		helper.getLevel().explode(husk, husk.getX(), husk.getY(), husk.getZ(), 2.0F, Level.ExplosionInteraction.NONE);
		helper.assertTrue(creeperTarget.getHealth() == creeperTarget.getMaxHealth(), "The creeper explosion should be blocked");
		TestUtil.assertCooldownTicks(
				helper, creeperTarget, creeperShield,
				Math.round(ReArm.CONFIG.mobs.explosionShieldDisableTime.get() * 20), "Shield blocking a creeper explosion"
		);
		helper.assertTrue(!TestUtil.isOnCooldown(huskTarget, huskShield), "Explosions from other mobs shouldn't disable shields");
		TestUtil.removePlayer(helper, creeperTarget);
		TestUtil.removePlayer(helper, huskTarget);
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void raisingAShieldJustInTimeParriesProjectiles(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		TestUtil.block(player, new ItemStack(Items.SHIELD));
		AbstractArrow arrow = TestUtil.arrow(helper, new Vec3(2.5, 2.5, 5.5), new ItemStack(Items.BOW));
		arrow.shoot(0, 0, -1, 1.0F, 0.0F);
		helper.getLevel().addFreshEntity(arrow);
		helper.succeedWhen(() -> {
			helper.assertTrue(player.getHealth() == player.getMaxHealth(), "The arrow should be blocked");
			helper.assertTrue(arrow.getDeltaMovement().z > 0.3, "A parried arrow should fly back with high speed, velocity was " + arrow.getDeltaMovement());
			arrow.discard();
			TestUtil.removePlayer(helper, player);
		});
	}

	@GameTest
	public void parryingMeleeAttacksKnocksBackTheAttacker(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		TestUtil.block(player, new ItemStack(Items.SHIELD));
		Mob attacker = helper.spawnWithNoFreeWill(HUSK, new Vec3(2.5, 1, 3.5));
		TestUtil.hurt(helper, player, helper.getLevel().damageSources().mobAttack(attacker), 4.0F);
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "The attack should be blocked");
		TestUtil.assertClose(helper, attacker.getDeltaMovement().horizontalDistance(), ReArm.CONFIG.shield.parryKnockback.get(), "Parried attacker knockback");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}
}
