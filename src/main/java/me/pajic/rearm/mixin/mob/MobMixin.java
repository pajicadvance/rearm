package me.pajic.rearm.mixin.mob;

import me.pajic.rearm.extension.MobExtension;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity implements MobExtension {

	protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
		super(entityType, level);
	}

	@Unique @Nullable private LivingEntity rearm$scheduledAttackTarget;
	@Unique private int rearm$scheduledAttackTicks;
	@Unique private int rearm$recoveryTicks;

	@Override
	public void rearm$scheduleAttack(LivingEntity target, int delay) {
		rearm$scheduledAttackTarget = target;
		rearm$scheduledAttackTicks = delay;
	}

	@Override
	public void rearm$startRecovery(int ticks) {
		rearm$recoveryTicks = Math.max(rearm$recoveryTicks, ticks);
	}

	@Override
	public boolean rearm$isAttackLocked() {
		return rearm$scheduledAttackTicks > 0 || rearm$recoveryTicks > 0;
	}

	@Inject(
			method = "serverAiStep",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/control/MoveControl;tick()V",
					shift = At.Shift.AFTER
			)
	)
	private void tickScheduledAttackAndRecovery(CallbackInfo ci) {
		Mob self = (Mob) (Object) this;
		if (rearm$scheduledAttackTicks > 0 && --rearm$scheduledAttackTicks == 0) {
			LivingEntity target = rearm$scheduledAttackTarget;
			rearm$scheduledAttackTarget = null;
			if (target != null) MobTweaks.performScheduledAttack(self, target);
		}
		if (rearm$recoveryTicks > 0) {
			rearm$recoveryTicks--;
			MobTweaks.tickRecovery(self, rearm$recoveryTicks);
		}
	}
}
