package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.pajic.rearm.extension.MobExtension;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//? >=26.1
import net.minecraft.server.level.ServerLevel;

@Mixin(MeleeAttackGoal.class)
public class MeleeAttackGoalMixin {

	@Shadow @Final protected PathfinderMob mob;

	@WrapMethod(method = "canPerformAttack")
	private boolean preventAttackWhileLocked(LivingEntity target, Operation<Boolean> original) {
		if (((MobExtension) mob).rearm$isAttackLocked()) return false;
		return original.call(target);
	}

	@WrapMethod(method = "canContinueToUse")
	private boolean keepTargetWhileLocked(Operation<Boolean> original) {
		LivingEntity target = mob.getTarget();
		if (((MobExtension) mob).rearm$isAttackLocked() && target != null && target.isAlive()) return true;
		return original.call();
	}

	@WrapOperation(
			method = "checkAndPerformAttack",
			at = @At(
					value = "INVOKE",
					//? >=26.1 {
					target = "Lnet/minecraft/world/entity/PathfinderMob;doHurtTarget(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)Z"
					//?} else {
					/*target = "Lnet/minecraft/world/entity/PathfinderMob;doHurtTarget(Lnet/minecraft/world/entity/Entity;)Z"
					*///?}
			)
	)
	//? >=26.1 {
	private boolean telegraphAttack(PathfinderMob instance, ServerLevel level, Entity target, Operation<Boolean> original) {
		if (!(target instanceof LivingEntity livingTarget)) return original.call(instance, level, target);
		return MobTweaks.onMeleeAttack(instance, livingTarget, () -> original.call(instance, level, target));
	}
	//?} else {
	/*private boolean telegraphAttack(PathfinderMob instance, Entity target, Operation<Boolean> original) {
		if (!(target instanceof LivingEntity livingTarget)) return original.call(instance, target);
		return MobTweaks.onMeleeAttack(instance, livingTarget, () -> original.call(instance, target));
	}
	*///?}
}
