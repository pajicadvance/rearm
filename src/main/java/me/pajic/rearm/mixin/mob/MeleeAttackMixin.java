package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? >=26.1
import net.minecraft.server.level.ServerLevel;

@Mixin(MeleeAttack.class)
public class MeleeAttackMixin {

	@WrapOperation(
			//? >=26.1 {
			method = "lambda$create$3",
			//?} elif fabric {
			/*method = "method_46990",
			*///?} else {
			/*method = "lambda$create$0",
			*///?}
			at = @At(
					value = "INVOKE",
					//? >=26.1 {
					target = "Lnet/minecraft/world/entity/Mob;doHurtTarget(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)Z"
					//?} else {
					/*target = "Lnet/minecraft/world/entity/Mob;doHurtTarget(Lnet/minecraft/world/entity/Entity;)Z"
					*///?}
			)
	)
	//? >=26.1 {
	private static boolean telegraphAttack(Mob instance, ServerLevel level, Entity target, Operation<Boolean> original) {
		if (!(target instanceof LivingEntity livingTarget)) return original.call(instance, level, target);
		return MobTweaks.onMeleeAttack(instance, livingTarget, () -> original.call(instance, level, target));
	}
	//?} else {
	/*private static boolean telegraphAttack(Mob instance, Entity target, Operation<Boolean> original) {
		if (!(target instanceof LivingEntity livingTarget)) return original.call(instance, target);
		return MobTweaks.onMeleeAttack(instance, livingTarget, () -> original.call(instance, target));
	}
	*///?}
}
