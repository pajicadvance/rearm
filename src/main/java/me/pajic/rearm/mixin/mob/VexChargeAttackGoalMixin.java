package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.ReArm;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.entity.monster.Vex$VexChargeAttackGoal")
public class VexChargeAttackGoalMixin {

	//~ if fabric && <26.1 'this$0' -> 'field_7412'
	@Shadow @Final Vex this$0;

	@Unique private int rearm$windupTicks;

	@Unique
	private Vex rearm$vex() {
		//~ if fabric && <26.1 'this$0' -> 'field_7412'
		return this$0;
	}

	@WrapMethod(method = "start")
	private void startWindup(Operation<Void> original) {
		if (ReArm.CONFIG.mobs.vexDashTelegraphing.get()) {
			Vex vex = rearm$vex();
			rearm$windupTicks = ReArm.CONFIG.mobs.vexDashTelegraphDelay.get();
			vex.setIsCharging(true);
			vex.getMoveControl().setWantedPosition(vex.getX(), vex.getY(), vex.getZ(), 0.25);
			vex.playSound(SoundEvents.VEX_CHARGE, 1.0F, 1.0F);
		} else {
			original.call();
		}
	}

	@WrapMethod(method = "canContinueToUse")
	private boolean continueWindup(Operation<Boolean> original) {
		if (rearm$windupTicks > 0) {
			Vex vex = rearm$vex();
			LivingEntity target = vex.getTarget();
			return vex.isCharging() && target != null && target.isAlive();
		}
		return original.call();
	}

	@WrapMethod(method = "tick")
	private void tickWindup(Operation<Void> original) {
		if (rearm$windupTicks > 0) {
			Vex vex = rearm$vex();
			LivingEntity target = vex.getTarget();
			if (target == null) return;
			vex.setDeltaMovement(vex.getDeltaMovement().scale(0.5));
			vex.getLookControl().setLookAt(target, 30.0F, 30.0F);
			if (--rearm$windupTicks == 0) {
				Vec3 eyePosition = target.getEyePosition();
				vex.getMoveControl().setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0);
			} else {
				vex.getMoveControl().setWantedPosition(vex.getX(), vex.getY(), vex.getZ(), 0.25);
			}
		} else {
			original.call();
		}
	}

	@Inject(
			method = "stop",
			at = @At("HEAD")
	)
	private void resetWindup(CallbackInfo ci) {
		rearm$windupTicks = 0;
	}
}
