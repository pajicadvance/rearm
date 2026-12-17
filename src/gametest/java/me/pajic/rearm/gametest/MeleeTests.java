package me.pajic.rearm.gametest;

import me.pajic.rearm.ability.CriticalCounterAbility;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class MeleeTests {

	private static float damageTaken(Mob mob) {
		return mob.getMaxHealth() - mob.getHealth();
	}

	@GameTest
	public void blockingStartsCriticalCounter(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
		TestUtil.block(player, new ItemStack(Items.SHIELD));
		helper.assertTrue(player.isBlocking(), "Shields should block as soon as they are raised");
		Mob attacker = helper.spawnWithNoFreeWill(HUSK, new Vec3(2.5, 1, 3.5));
		helper.assertTrue(!CriticalCounterAbility.isCounterActive(player), "Critical counter shouldn't be active before blocking");
		TestUtil.hurt(helper, player, helper.getLevel().damageSources().mobAttack(attacker), 4.0F);
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "The attack should be blocked");
		helper.assertTrue(CriticalCounterAbility.isCounterActive(player), "Blocking an attack should start the critical counter");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void criticalCounterReplacesVanillaCrits(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 3.5, 1, 1.5, 0.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
		Mob normal = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(0.5, 1, 6.5));
		Mob falling = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(3.5, 1, 6.5));
		Mob countered = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(6.5, 1, 6.5));
		TestUtil.fullAttackStrength(player);
		player.attack(normal);
		player.setOnGround(false);
		player.fallDistance = 2;
		TestUtil.fullAttackStrength(player);
		player.attack(falling);
		player.setOnGround(true);
		player.fallDistance = 0;
		CriticalCounterAbility.startCounter(player);
		TestUtil.fullAttackStrength(player);
		player.attack(countered);
		float base = damageTaken(normal);
		helper.assertTrue(base > 0, "The attack should deal damage");
		TestUtil.assertClose(helper, damageTaken(falling), base, "Falling sword attack damage without a counter");
		TestUtil.assertClose(helper, damageTaken(countered), base * 1.5F, "Critical counter attack damage");
		CriticalCounterAbility.removePlayerCounterConditionData(player.getUUID());
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void sweepingEdgeIncreasesRange(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 3.5, 1, 0.5, 0.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, TestUtil.enchanted(helper, Items.IRON_SWORD, Enchantments.SWEEPING_EDGE, 3));
		Mob target = helper.spawnWithNoFreeWill(PIG, new Vec3(3.5, 1, 3.0));
		Mob farAway = helper.spawnWithNoFreeWill(PIG, new Vec3(0.0, 1, 4.0));
		TestUtil.fullAttackStrength(player);
		player.attack(target);
		helper.assertTrue(damageTaken(target) > 0, "The attacked mob should take damage");
		helper.assertTrue(damageTaken(farAway) > 0, "Sweeping Edge III should hit mobs further than 3 blocks away from the player");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void sweepingEdgeDamageCountsOnlyHitMobs(GameTestHelper helper) {
		ServerPlayer player = TestUtil.player(helper, 3.5, 1, 0.5, 0.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, TestUtil.enchanted(helper, Items.IRON_SWORD, Enchantments.SWEEPING_EDGE, 1));
		Mob target = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(3.5, 1, 3.5));
		Mob swept = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(1.5, 1, 2.5));
		Mob outOfRange = helper.spawnWithNoFreeWill(PIG, new Vec3(3.5, 1, 5.5));
		TestUtil.fullAttackStrength(player);
		player.attack(target);
		helper.assertTrue(damageTaken(outOfRange) == 0, "Mobs further than 4 blocks away from the player shouldn't be hit");
		float sweptDamage = damageTaken(swept);
		helper.assertTrue(sweptDamage > 0, "The swept mob should take damage");
		target.discard();
		swept.discard();
		outOfRange.discard();
		Mob controlTarget = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(3.5, 1, 3.5));
		Mob controlSwept = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(1.5, 1, 2.5));
		TestUtil.fullAttackStrength(player);
		player.attack(controlTarget);
		TestUtil.assertClose(helper, sweptDamage, damageTaken(controlSwept), "Sweep damage with a mob nearby that wasn't hit");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}
}
