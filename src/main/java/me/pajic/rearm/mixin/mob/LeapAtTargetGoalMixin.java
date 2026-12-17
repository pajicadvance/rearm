package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.extension.LeapAtTargetGoalExtension;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LeapAtTargetGoal.class)
public class LeapAtTargetGoalMixin implements LeapAtTargetGoalExtension {

	@Shadow @Final private Mob mob;
	@Shadow private LivingEntity target;
	@Shadow @Final private float yd;

	@Unique private static final double AIR_DRAG = 0.91;
	@Unique private static final double MAX_LEAP_SPEED = 1.5;
	@Unique private static final double LEAP_LANDING_DISTANCE = 1.2;
	@Unique private static final double WALKING_SPEED_PER_ATTRIBUTE = 2.1585;
	@Unique private static final double SPRINTING_SPEED_MULTIPLIER = 1.3;

	@Unique private int rearm$windupTicks;
	@Unique private boolean rearm$leaping;

	@WrapMethod(method = "start")
	private void startWindup(Operation<Void> original) {
		if (!rearm$leaping && MobTweaks.shouldTelegraphLeap(mob)) {
			rearm$windupTicks = ReArm.CONFIG.mobs.leapTelegraphDelay.get();
			mob.getNavigation().stop();
			SoundEvent sound = ((MobInvoker) mob).rearm$getAmbientSound();
			if (sound != null) mob.playSound(sound, 1.0F, 1.4F + mob.getRandom().nextFloat() * 0.2F);
		} else if (MobTweaks.shouldImproveLeap(mob)) rearm$leap();
		else original.call();
	}

	@WrapMethod(method = "canContinueToUse")
	private boolean continueWindup(Operation<Boolean> original) {
		if (rearm$windupTicks > 0) return target != null && target.isAlive() && mob.onGround();
		return original.call();
	}

	@Override
	public boolean rearm$isWindingUp() {
		return rearm$windupTicks > 0;
	}

	@Override
	public void rearm$tickWindup() {
		if (rearm$windupTicks > 0) {
			mob.getNavigation().stop();
			mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.0, 1.0, 0.0));
			mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
			if (--rearm$windupTicks == 0) {
				rearm$leaping = true;
				((LeapAtTargetGoal) (Object) this).start();
				rearm$leaping = false;
			}
		}
	}

	@Override
	public void rearm$stopWindup() {
		rearm$windupTicks = 0;
	}

	@ModifyExpressionValue(
			method = "canUse",
			at = @At(
					value = "CONSTANT",
					args = "doubleValue=16.0"
			)
	)
	private double extendLeapRange(double original) {
		if (!MobTweaks.shouldImproveLeap(mob)) return original;
		double range = ReArm.CONFIG.mobs.leapRange.get();
		return range * range;
	}

	@Unique
	private void rearm$leap() {
		int airTicks = rearm$airTicks();
		Vec3 predicted = target.position().add(rearm$targetMovement().scale(airTicks));
		Vec3 delta = new Vec3(predicted.x - mob.getX(), 0.0, predicted.z - mob.getZ());
		double distance = delta.length() - LEAP_LANDING_DISTANCE;
		if (distance > 0.0) {
			double groundDrag = mob.level().getBlockState(mob.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * AIR_DRAG;
			double landingFactor = Math.pow(AIR_DRAG, airTicks);
			double speed = distance / ((1.0 - landingFactor) / (1.0 - AIR_DRAG) + landingFactor * groundDrag / (1.0 - groundDrag));
			delta = delta.normalize().scale(Math.min(speed, MAX_LEAP_SPEED));
		} else delta = Vec3.ZERO;
		mob.setDeltaMovement(delta.x, yd, delta.z);
		mob.setOnGround(false);
	}

	@Unique
	private int rearm$airTicks() {
		double gravity = mob.getGravity();
		double y = 0.0;
		double velocity = yd;
		int ticks = 0;
		while (ticks < 100 && (ticks == 0 || y > 0.0)) {
			y += velocity;
			velocity = (velocity - gravity) * 0.98;
			ticks++;
		}
		return ticks;
	}

	@Unique
	private Vec3 rearm$targetMovement() {
		Vec3 movement = target.getKnownMovement().multiply(1.0, 0.0, 1.0);
		double walkingSpeed = target.getAttributeValue(Attributes.MOVEMENT_SPEED) * WALKING_SPEED_PER_ATTRIBUTE;
		if (target.isSprinting()) walkingSpeed /= SPRINTING_SPEED_MULTIPLIER;
		return movement.length() > walkingSpeed ? movement.normalize().scale(walkingSpeed) : movement;
	}
}
