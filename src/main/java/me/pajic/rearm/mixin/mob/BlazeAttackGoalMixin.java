package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.pajic.rearm.ReArm;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//~ if <26.1 'entity.Entity' -> 'entity.player.Player'
import net.minecraft.world.entity.Entity;

@Mixin(targets = "net.minecraft.world.entity.monster.Blaze$BlazeAttackGoal")
public class BlazeAttackGoalMixin {

	@Shadow @Final private Blaze blaze;

	@WrapOperation(
			method = "tick",
			at = @At(
					value = "INVOKE",
					//~ if <26.1 'entity/Entity' -> 'entity/player/Player'
					target = "Lnet/minecraft/world/level/Level;levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V"
			)
	)
	//~ if <26.1 'Entity source' -> 'Player source'
	private void extendShootSoundRange(Level instance, Entity source, int type, BlockPos pos, int data, Operation<Void> original) {
		if (ReArm.CONFIG.mobs.extendedBlazeShootSoundRange.get() && type == 1018) {
			float range = (float) blaze.getAttributeValue(Attributes.FOLLOW_RANGE) + ReArm.CONFIG.mobs.blazeShootSoundRangeBeyondFollowRange.get();
			instance.playSound(
					null, blaze.getX(), blaze.getY(), blaze.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE,
					Math.max(2.0F, range / 16.0F), (blaze.getRandom().nextFloat() - blaze.getRandom().nextFloat()) * 0.2F + 1.0F
			);
		} else {
			original.call(instance, source, type, pos, data);
		}
	}
}
