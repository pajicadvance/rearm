package me.pajic.rearm.mob;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.config.ModConfig;
import me.pajic.rearm.extension.MobExtension;
import me.pajic.rearm.util.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.BooleanSupplier;

public class MobTweaks {

	public static final byte CUBE_MOB_JUMP_WINDUP_EVENT = 120;
	private static final Set<Identifier> ATTACK_EVENT_ANIMATED_MOBS = Set.of(
			Identifier.withDefaultNamespace("hoglin"),
			Identifier.withDefaultNamespace("zoglin"),
			Identifier.withDefaultNamespace("ravager"),
			Identifier.withDefaultNamespace("warden"),
			Identifier.withDefaultNamespace("iron_golem"),
			Identifier.withDefaultNamespace("creaking")
	);
	private static final byte ATTACK_EVENT = 4;

	@Nullable private static Entity suppressedAttackEventEntity;

	public static Identifier typeId(Entity entity) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
	}

	public static boolean isIn(Set<Identifier> set, @Nullable Entity entity) {
		return entity != null && !set.isEmpty() && set.contains(typeId(entity));
	}

	public static boolean shouldTelegraphMelee(Mob mob) {
		ModConfig.Mobs config = ReArm.CONFIG.mobs;
		return config.meleeTelegraphing.get() &&
				(!config.meleeTelegraphingHostileOnly.get() || mob instanceof Enemy) &&
				!isIn(config.meleeTelegraphingExcludedMobs, mob);
	}

	public static boolean shouldTelegraphLeap(Mob mob) {
		return ReArm.CONFIG.mobs.leapTelegraphing.get() && !isIn(ReArm.CONFIG.mobs.leapTelegraphingExcludedMobs, mob);
	}

	public static boolean shouldImproveLeap(Mob mob) {
		return ReArm.CONFIG.mobs.improvedLeapAttack.get() && !isIn(ReArm.CONFIG.mobs.improvedLeapAttackExcludedMobs, mob);
	}

	public static boolean shouldTelegraphCubeJump(Mob mob) {
		return ReArm.CONFIG.mobs.slimeJumpTelegraphing.get() && !isIn(ReArm.CONFIG.mobs.slimeJumpTelegraphingExcludedMobs, mob);
	}

	public static boolean isHeavyHitter(Mob mob) {
		return ReArm.CONFIG.mobs.heavyHitterRecovery.get() && ModTags.is(mob, ModTags.HEAVY_HITTERS);
	}

	public static boolean onMeleeAttack(Mob mob, LivingEntity target, BooleanSupplier attack) {
		if (shouldTelegraphMelee(mob)) {
			((MobExtension) mob).rearm$scheduleAttack(target, ReArm.CONFIG.mobs.meleeTelegraphDelay.get());
			if (ATTACK_EVENT_ANIMATED_MOBS.contains(typeId(mob))) {
				mob.level().broadcastEntityEvent(mob, ATTACK_EVENT);
			}
			return true;
		}
		boolean hit = attack.getAsBoolean();
		if (hit) startRecoveryIfHeavy(mob);
		return hit;
	}

	public static void performScheduledAttack(Mob mob, LivingEntity target) {
		if (!canLandScheduledAttack(mob, target)) return;
		if (ATTACK_EVENT_ANIMATED_MOBS.contains(typeId(mob))) suppressedAttackEventEntity = mob;
		boolean hit;
		try {
			//? >=26.1 {
			hit = mob.doHurtTarget((ServerLevel) mob.level(), target);
			//?} else {
			/*hit = mob.doHurtTarget(target);
			*///?}
		} finally {
			suppressedAttackEventEntity = null;
		}
		if (hit) startRecoveryIfHeavy(mob);
	}

	private static boolean canLandScheduledAttack(Mob mob, LivingEntity target) {
		return mob.isAlive() &&
				target.isAlive() &&
				!target.isRemoved() &&
				target.level() == mob.level() &&
				mob.isWithinMeleeAttackRange(target) &&
				mob.getSensing().hasLineOfSight(target);
	}

	private static void startRecoveryIfHeavy(Mob mob) {
		if (isHeavyHitter(mob)) {
			((MobExtension) mob).rearm$startRecovery(Math.round(ReArm.CONFIG.mobs.heavyHitterRecoveryTime.get() * 20));
		}
	}

	public static void tickRecovery(Mob mob, int remainingTicks) {
		mob.getNavigation().stop();
		mob.setSpeed(0.0F);
		mob.setZza(0.0F);
		mob.setXxa(0.0F);
		mob.setJumping(false);
		if (!mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_COOLING_DOWN)) {
			mob.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, remainingTicks);
		}
		mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
	}

	public static boolean isSuppressedAttackEvent(Entity entity, byte event) {
		return event == ATTACK_EVENT && entity == suppressedAttackEventEntity;
	}
}
