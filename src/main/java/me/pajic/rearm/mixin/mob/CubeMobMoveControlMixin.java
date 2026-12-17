package me.pajic.rearm.mixin.mob;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.2 'cubemob.AbstractCubeMob$CubeMobMoveControl' -> 'Slime$SlimeMoveControl'
@Mixin(targets = "net.minecraft.world.entity.monster.cubemob.AbstractCubeMob$CubeMobMoveControl")
public class CubeMobMoveControlMixin {

	@Shadow private int jumpDelay;
	@Shadow private boolean isAggressive;

	@Unique private boolean rearm$telegraphed;

	@SuppressWarnings("rawtypes")
    @Inject(
			method = "tick",
			at = @At("HEAD")
	)
	private void telegraphJump(CallbackInfo ci) {
		if (!isAggressive || rearm$telegraphed) return;
        MoveControl self = (MoveControl) (Object) this;
		Mob mob = ((MoveControlAccessor) this).rearm$getMob();
		if (!MobTweaks.shouldTelegraphCubeJump(mob)) return;
		if (self.hasWanted() && mob.onGround() && jumpDelay <= ReArm.CONFIG.mobs.slimeJumpTelegraphDelay.get()) {
			rearm$telegraphed = true;
			mob.level().broadcastEntityEvent(mob, MobTweaks.CUBE_MOB_JUMP_WINDUP_EVENT);
		}
	}

	@Inject(
			method = "tick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/control/JumpControl;jump()V",
					shift = At.Shift.AFTER
			)
	)
	private void extendJumpDelay(CallbackInfo ci) {
		rearm$telegraphed = false;
		if (isAggressive && MobTweaks.shouldTelegraphCubeJump(((MoveControlAccessor) this).rearm$getMob())) {
			jumpDelay = Math.max(jumpDelay, ReArm.CONFIG.mobs.slimeJumpTelegraphDelay.get());
		}
	}
}
