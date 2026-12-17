package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.extension.MobExtension;
import me.pajic.rearm.extension.LeapAtTargetGoalExtension;
import me.pajic.rearm.gametest.mixin.GuardianInvoker;
import me.pajic.rearm.gametest.mixin.MobAccessor;
import me.pajic.rearm.mob.AttributeOverrides;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.resources.Identifier;
import me.pajic.rearm.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class MobTests {

	@GameTest
	public void defaultTagsAreLoaded(GameTestHelper helper) {
		assertTagged(helper, ModTags.HEAVY_HITTERS, List.of(VINDICATOR, PIGLIN_BRUTE, HOGLIN, ENDERMAN), List.of(ZOMBIE));
		assertTagged(helper, ModTags.SHIELD_DISABLING_EXPLOSION_SOURCES, List.of(CREEPER), List.of(GHAST));
		assertTagged(helper, ModTags.GUARDIAN_BEAM_INTERRUPTING_PROJECTILES, List.of(TRIDENT), List.of(ARROW));
		assertTagged(
				helper, ModTags.LIGHTNING_IMMUNE_MOBS,
				List.of(CREEPER, WITCH, ZOMBIFIED_PIGLIN, MOOSHROOM),
				List.of(ZOMBIE)
		);
		helper.succeed();
	}

	private static void assertTagged(
			GameTestHelper helper,
			net.minecraft.tags.TagKey<EntityType<?>> tag,
			List<EntityType<?>> included,
			List<EntityType<?>> excluded
	) {
		for (EntityType<?> type : included) {
			helper.assertTrue(type.builtInRegistryHolder().is(tag), type + " should be in " + tag);
		}
		for (EntityType<?> type : excluded) {
			helper.assertTrue(!type.builtInRegistryHolder().is(tag), type + " shouldn't be in " + tag);
		}
	}

	@GameTest
	public void attributeOverridesAreApplied(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob spider = helper.spawnWithNoFreeWill(SPIDER, new Vec3(1.5, 1, 1.5));
		Mob caveSpider = helper.spawnWithNoFreeWill(CAVE_SPIDER, new Vec3(4.5, 1, 1.5));
		Mob creeper = helper.spawnWithNoFreeWill(CREEPER, new Vec3(1.5, 1, 4.5));
		Mob vex = helper.spawnWithNoFreeWill(VEX, new Vec3(4.5, 1, 4.5));
		Mob zombie = helper.spawnWithNoFreeWill(HUSK, new Vec3(6.5, 1, 6.5));
		TestUtil.assertClose(helper, spider.getMaxHealth(), 20, "Spider max health");
		TestUtil.assertClose(helper, spider.getHealth(), 20, "Spider spawn health");
		TestUtil.assertClose(helper, spider.getAttributeValue(Attributes.STEP_HEIGHT), 1.0, "Spider step height");
		TestUtil.assertClose(helper, spider.getAttributeValue(Attributes.SAFE_FALL_DISTANCE), 6.0, "Spider safe fall distance");
		TestUtil.assertClose(helper, TestUtil.baseValue(spider, Attributes.MAX_HEALTH), 16, "Spider base max health");
		TestUtil.assertClose(helper, caveSpider.getAttributeValue(Attributes.STEP_HEIGHT), 1.0, "Cave spider step height");
		TestUtil.assertClose(helper, caveSpider.getAttributeValue(Attributes.SAFE_FALL_DISTANCE), 6.0, "Cave spider safe fall distance");
		TestUtil.assertClose(helper, caveSpider.getMaxHealth(), 12, "Cave spider max health");
		TestUtil.assertClose(helper, creeper.getMaxHealth(), 16, "Creeper max health");
		TestUtil.assertClose(helper, vex.getMaxHealth(), 1, "Vex max health");
		TestUtil.assertClose(helper, zombie.getMaxHealth(), 20, "Husk max health");
		helper.assertTrue(AttributeOverrides.forType(HUSK).isEmpty(), "Husks shouldn't have attribute overrides");
		helper.succeed();
	}

	@GameTest
	public void attributeOverridesSurviveSaving(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob spider = helper.spawnWithNoFreeWill(SPIDER, new Vec3(2.5, 1, 2.5));
		spider.setHealth(18);
		Mob copy = TestUtil.reload(helper, spider);
		TestUtil.assertClose(helper, copy.getMaxHealth(), 20, "Reloaded spider max health");
		TestUtil.assertClose(helper, copy.getHealth(), 18, "Reloaded spider health above vanilla max");
		TestUtil.assertClose(helper, TestUtil.baseValue(copy, Attributes.MAX_HEALTH), 16, "Reloaded spider base max health");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void meleeAttacksAreTelegraphed(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob husk = helper.spawnWithNoFreeWill(HUSK, new Vec3(1.5, 1, 1.5));
		LivingEntity huskTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 2.6));
		Mob vindicator = helper.spawnWithNoFreeWill(VINDICATOR, new Vec3(5.5, 1, 1.5));
		LivingEntity vindicatorTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(5.5, 1, 2.6));
		int delay = ReArm.CONFIG.mobs.meleeTelegraphDelay.get();
		int recovery = Math.round(ReArm.CONFIG.mobs.heavyHitterRecoveryTime.get() * 20);
		helper.runAfterDelay(2, () -> {
			MobTweaks.onMeleeAttack(husk, huskTarget, () -> TestUtil.doHurtTarget(helper, husk, huskTarget));
			MobTweaks.onMeleeAttack(vindicator, vindicatorTarget, () -> TestUtil.doHurtTarget(helper, vindicator, vindicatorTarget));
			helper.assertTrue(huskTarget.getHealth() == huskTarget.getMaxHealth(), "Telegraphed attacks shouldn't hit immediately");
			helper.assertTrue(((MobExtension) husk).rearm$isAttackLocked(), "Telegraphing mobs shouldn't start other attacks");
		});
		helper.runAfterDelay(2 + delay + 2, () -> {
			helper.assertTrue(huskTarget.getHealth() < huskTarget.getMaxHealth(), "Telegraphed attacks should hit after the delay");
			helper.assertTrue(vindicatorTarget.getHealth() < vindicatorTarget.getMaxHealth(), "Telegraphed heavy attacks should hit after the delay");
			helper.assertTrue(!((MobExtension) husk).rearm$isAttackLocked(), "Normal mobs should be able to attack right after hitting");
			helper.assertTrue(((MobExtension) vindicator).rearm$isAttackLocked(), "Heavy hitters should recover after hitting");
		});
		helper.runAfterDelay(2 + delay + recovery + 4, () -> {
			helper.assertTrue(!((MobExtension) vindicator).rearm$isAttackLocked(), "Heavy hitters should recover within the configured time");
			helper.succeed();
		});
	}

	@GameTest
	public void heavyHittersRecoverAfterBlockedAttacks(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 1.5, 1, 1.5, 0.0F);
		TestUtil.block(player, new ItemStack(Items.SHIELD));
		Mob vindicator = helper.spawnWithNoFreeWill(VINDICATOR, new Vec3(1.5, 1, 2.6));
		TestUtil.doHurtTarget(helper, vindicator, player);
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "The attack should be blocked");
		helper.assertTrue(((MobExtension) vindicator).rearm$isAttackLocked(), "Heavy hitters should recover after a blocked attack");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void heavyHittersKeepTheirTargetWhileRecovering(GameTestHelper helper) {
		TestUtil.floor(helper);
		PathfinderMob vindicator = (PathfinderMob) helper.spawnWithNoFreeWill(VINDICATOR, new Vec3(1.5, 1, 1.5));
		LivingEntity target = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 2.6));
		vindicator.setTarget(target);
		MeleeAttackGoal goal = new MeleeAttackGoal(vindicator, 1.0, false);
		vindicator.getNavigation().stop();
		helper.assertTrue(!goal.canContinueToUse(), "Melee goal should stop without a path when not recovering");
		((MobExtension) vindicator).rearm$startRecovery(20);
		helper.assertTrue(goal.canContinueToUse(), "Melee goal should continue while recovering");
		helper.succeed();
	}

	@GameTest(maxTicks = 300)
	public void spiderLeapsCatchWalkingButNotSprintingTargets(GameTestHelper helper) {
		int floorY = 150;
		double[] startDistances = {3.0, 4.5, 6.0};
		double walkingSpeed = 0.2159;
		double sprintingSpeed = 0.2806;
		int runTicks = 60;
		int lanes = startDistances.length * 2;
		List<Mob> spiders = new ArrayList<>();
		List<ServerPlayer> players = new ArrayList<>();
		int[] runStart = new int[lanes];
		int[] hitTicks = new int[lanes];
		List<int[]> forcedChunks = new ArrayList<>();
		BlockPos runwayStart = helper.absolutePos(new BlockPos(0, floorY, 0));
		BlockPos runwayEnd = helper.absolutePos(new BlockPos(lanes * 4 + 1, floorY, 40));
		for (int chunkX = Math.min(runwayStart.getX(), runwayEnd.getX()) >> 4; chunkX <= Math.max(runwayStart.getX(), runwayEnd.getX()) >> 4; chunkX++) {
			for (int chunkZ = Math.min(runwayStart.getZ(), runwayEnd.getZ()) >> 4; chunkZ <= Math.max(runwayStart.getZ(), runwayEnd.getZ()) >> 4; chunkZ++) {
				if (helper.getLevel().setChunkForced(chunkX, chunkZ, true)) forcedChunks.add(new int[]{chunkX, chunkZ});
			}
		}
		for (int lane = 0; lane < lanes; lane++) {
			int x = 1 + lane * 4;
			for (int dx = -1; dx <= 1; dx++) {
				for (int z = 0; z < 40; z++) helper.setBlock(x + dx, floorY, z, Blocks.STONE);
			}
			ServerPlayer player = TestUtil.player(helper, x + 0.5, floorY + 1, 1.5 + startDistances[lane % startDistances.length], 0.0F);
			player.setSprinting(lane >= startDistances.length);
			Mob spider = helper.spawn(SPIDER, new Vec3(x + 0.5, floorY + 1, 1.5));
			spider.setTarget(player);
			spiders.add(spider);
			players.add(player);
			runStart[lane] = -1;
			hitTicks[lane] = -1;
		}
		int[] tick = {0};
		helper.onEachTick(() -> {
			tick[0]++;
			for (int lane = 0; lane < lanes; lane++) {
				ServerPlayer player = players.get(lane);
				Mob spider = spiders.get(lane);
				spider.setTarget(player);
				if (runStart[lane] < 0) {
					if (isLeapWindingUp(spider)) {
						runStart[lane] = tick[0];
					} else {
						player.setPos(spider.getX(), player.getY(), spider.getZ() + startDistances[lane % startDistances.length]);
						player.setKnownMovement(Vec3.ZERO);
						continue;
					}
				}
				if (tick[0] - runStart[lane] > runTicks) continue;
				if (hitTicks[lane] < 0 && player.getHealth() < player.getMaxHealth()) hitTicks[lane] = tick[0] - runStart[lane];
				double speed = lane >= startDistances.length ? sprintingSpeed : walkingSpeed;
				player.setPos(player.getX(), player.getY(), player.getZ() + speed);
				player.setKnownMovement(new Vec3(0.0, 0.0, speed));
				player.setOnGround(true);
			}
		});
		String[] outcome = {null};
		helper.succeedWhen(() -> {
			if (outcome[0] != null) {
				helper.assertTrue(outcome[0].isEmpty(), outcome[0]);
				return;
			}
			for (int lane = 0; lane < lanes; lane++) {
				helper.assertTrue(runStart[lane] >= 0 && tick[0] - runStart[lane] > runTicks, "Lane " + lane + " still running, start " + runStart[lane] + ", distance " + String.format("%.2f", spiders.get(lane).distanceTo(players.get(lane))) + ", ground " + spiders.get(lane).onGround());
			}
			StringBuilder result = new StringBuilder();
			boolean ok = true;
			for (int lane = 0; lane < lanes; lane++) {
				boolean sprint = lane >= startDistances.length;
				boolean hit = hitTicks[lane] >= 0;
				result.append(sprint ? "sprint " : "walk ").append(startDistances[lane % startDistances.length]).append(": ").append(hit ? "hit after " + hitTicks[lane] : "miss").append("; ");
				if (hit == sprint) ok = false;
			}
			for (int lane = 0; lane < lanes; lane++) {
				TestUtil.removePlayer(helper, players.get(lane));
				spiders.get(lane).discard();
				int x = 1 + lane * 4;
				for (int dx = -1; dx <= 1; dx++) {
					for (int z = 0; z < 40; z++) helper.setBlock(x + dx, floorY, z, Blocks.AIR);
				}
			}
			forcedChunks.forEach(chunk -> helper.getLevel().setChunkForced(chunk[0], chunk[1], false));
			ReArm.LOGGER.info("Spider leap lanes: {}", result);
			outcome[0] = ok ? "" : "Spiders should hit walking targets and miss sprinting ones: " + result;
			helper.assertTrue(ok, outcome[0]);
		});
	}

	private static boolean isLeapWindingUp(Mob mob) {
		return ((MobAccessor) mob).rearm$getGoalSelector().getAvailableGoals().stream().anyMatch(goal ->
				goal.isRunning() && goal.getGoal() instanceof LeapAtTargetGoal leap && ((LeapAtTargetGoalExtension) leap).rearm$isWindingUp()
		);
	}

	@GameTest(maxTicks = 60)
	public void leapsAreTelegraphedUnlessExcluded(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob spider = helper.spawnWithNoFreeWill(SPIDER, new Vec3(1.5, 1, 1.5));
		Mob wolf = helper.spawnWithNoFreeWill(WOLF, new Vec3(3.5, 1, 1.5));
		Mob ocelot = helper.spawnWithNoFreeWill(OCELOT, new Vec3(5.5, 1, 1.5));
		LivingEntity spiderTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 4.5));
		LivingEntity wolfTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(3.5, 1, 4.5));
		LivingEntity ocelotTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(5.5, 1, 4.5));
		int delay = ReArm.CONFIG.mobs.leapTelegraphDelay.get();
		helper.runAfterDelay(10, () -> {
			spider.setTarget(spiderTarget);
			wolf.setTarget(wolfTarget);
			ocelot.setTarget(ocelotTarget);
			LeapAtTargetGoal spiderGoal = new LeapAtTargetGoal(spider, 0.4F);
			LeapAtTargetGoal wolfGoal = new LeapAtTargetGoal(wolf, 0.4F);
			LeapAtTargetGoal ocelotGoal = new LeapAtTargetGoal(ocelot, 0.3F);
			helper.assertTrue(canUseEventually(spiderGoal), "Spider should be able to leap");
			helper.assertTrue(canUseEventually(wolfGoal), "Wolf should be able to leap");
			helper.assertTrue(canUseEventually(ocelotGoal), "Ocelot should be able to leap");
			Set<Identifier> excluded = Set.copyOf(ReArm.CONFIG.mobs.leapTelegraphingExcludedMobs.get());
			ReArm.CONFIG.mobs.leapTelegraphingExcludedMobs.validateAndSet(Set.of(MobTweaks.typeId(ocelot)));
			try {
				ocelotGoal.start();
				TestUtil.assertClose(helper, ocelot.getDeltaMovement().y, 0.3, "Excluded mobs should leap immediately");
				spiderGoal.start();
				wolfGoal.start();
			} finally {
				ReArm.CONFIG.mobs.leapTelegraphingExcludedMobs.validateAndSet(excluded);
			}
			for (int i = 0; i < delay - 1; i++) {
				spiderGoal.tick();
				wolfGoal.tick();
			}
			helper.assertTrue(spider.getDeltaMovement().y < 0.4, "Spider shouldn't leap before the windup ends");
			helper.assertTrue(wolf.getDeltaMovement().y < 0.4, "Wolf shouldn't leap before the windup ends");
			spiderGoal.tick();
			wolfGoal.tick();
			TestUtil.assertClose(helper, spider.getDeltaMovement().y, 0.4, "Spider should leap after the windup");
			TestUtil.assertClose(helper, wolf.getDeltaMovement().y, 0.4, "Wolf should leap after the windup");
			helper.assertTrue(spider.getDeltaMovement().z > 0, "Spider should leap towards its target");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 60)
	public void telegraphedLeapsStayVanillaWithoutImprovedLeaps(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob cat = helper.spawnWithNoFreeWill(CAT, new Vec3(1.5, 1, 1.5));
		LivingEntity target = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 4.5));
		int delay = ReArm.CONFIG.mobs.leapTelegraphDelay.get();
		helper.runAfterDelay(10, () -> {
			cat.setTarget(target);
			LeapAtTargetGoal goal = new LeapAtTargetGoal(cat, 0.3F);
			helper.assertTrue(canUseEventually(goal), "Cat should be able to leap");
			Set<Identifier> excluded = Set.copyOf(ReArm.CONFIG.mobs.improvedLeapAttackExcludedMobs.get());
			ReArm.CONFIG.mobs.improvedLeapAttackExcludedMobs.validateAndSet(Set.of(MobTweaks.typeId(cat)));
			try {
				goal.start();
				for (int i = 0; i < delay - 1; i++) goal.tick();
				helper.assertTrue(cat.getDeltaMovement().y < 0.3, "Cat shouldn't leap before the windup ends");
				goal.tick();
			} finally {
				ReArm.CONFIG.mobs.improvedLeapAttackExcludedMobs.validateAndSet(excluded);
			}
			TestUtil.assertClose(helper, cat.getDeltaMovement().y, 0.3, "Cat should leap after the windup");
			TestUtil.assertClose(helper, cat.getDeltaMovement().z, 0.4, "Cat should use the vanilla leap speed");
			helper.succeed();
		});
	}

	private static boolean canUseEventually(LeapAtTargetGoal goal) {
		for (int i = 0; i < 200; i++) {
			if (goal.canUse()) return true;
		}
		return false;
	}

	@GameTest
	public void modifiedGoalsAreApplied(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob blaze = helper.spawn(BLAZE, new Vec3(1.5, 1, 1.5));
		Mob vex = helper.spawn(VEX, new Vec3(4.5, 1, 4.5));
		helper.assertTrue(blaze.isAlive() && vex.isAlive(), "Mobs with modified goals should spawn");
		helper.succeed();
	}

	@GameTest
	public void lightningImmuneMobsAreUnharmed(GameTestHelper helper) {
		TestUtil.floor(helper);
		Creeper creeper = helper.spawnWithNoFreeWill(CREEPER, new Vec3(1.5, 1, 1.5));
		Mob witch = helper.spawnWithNoFreeWill(WITCH, new Vec3(4.5, 1, 1.5));
		Mob husk = helper.spawnWithNoFreeWill(HUSK, new Vec3(1.5, 1, 4.5));
		LightningBolt bolt = TestUtil.create(helper, LIGHTNING_BOLT);
		creeper.thunderHit(helper.getLevel(), bolt);
		witch.thunderHit(helper.getLevel(), bolt);
		husk.thunderHit(helper.getLevel(), bolt);
		helper.assertTrue(creeper.isPowered(), "Lightning should still charge creepers");
		helper.assertTrue(creeper.getHealth() == creeper.getMaxHealth() && !creeper.isOnFire(), "Lightning shouldn't harm creepers");
		helper.assertTrue(witch.getHealth() == witch.getMaxHealth() && !witch.isOnFire(), "Lightning shouldn't harm witches");
		helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "Lightning should harm husks");
		helper.succeed();
	}

	@GameTest
	public void tridentsInterruptGuardianBeams(GameTestHelper helper) {
		TestUtil.floor(helper);
		Guardian tridentGuardian = helper.spawnWithNoFreeWill(GUARDIAN, new Vec3(1.5, 1, 1.5));
		Guardian arrowGuardian = helper.spawnWithNoFreeWill(GUARDIAN, new Vec3(5.5, 1, 1.5));
		LivingEntity tridentTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 5.5));
		LivingEntity arrowTarget = helper.spawnWithNoFreeWill(PIG, new Vec3(5.5, 1, 5.5));
		aim(tridentGuardian, tridentTarget);
		aim(arrowGuardian, arrowTarget);
		AbstractArrow trident = TestUtil.trident(helper, new Vec3(1.5, 3, 1.5), new ItemStack(Items.TRIDENT));
		AbstractArrow arrow = TestUtil.arrow(helper, new Vec3(5.5, 3, 1.5), new ItemStack(Items.BOW));
		TestUtil.hurt(helper, tridentGuardian, helper.getLevel().damageSources().trident(trident, null), 1.0F);
		TestUtil.hurt(helper, arrowGuardian, helper.getLevel().damageSources().arrow(arrow, null), 1.0F);
		helper.assertTrue(tridentGuardian.getTarget() == null, "A trident hit should interrupt the guardian's beam");
		helper.assertTrue(arrowGuardian.getTarget() == arrowTarget, "An arrow hit shouldn't interrupt the guardian's beam");
		helper.succeed();
	}

	private static void aim(Guardian guardian, LivingEntity target) {
		guardian.setTarget(target);
		((GuardianInvoker) guardian).rearm$setActiveAttackTarget(target.getId());
	}
}
