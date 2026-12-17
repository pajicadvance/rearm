package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.util.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Guardian;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Guardian.class)
public class GuardianMixin {

	@Inject(
			//~ if <26.1 'hurtServer' -> 'hurt'
			method = "hurtServer",
			at = @At("HEAD")
	)
	private void interruptBeam(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) DamageSource source) {
		Guardian self = (Guardian) (Object) this;
		if (ReArm.CONFIG.mobs.guardianBeamInterruption.get() && self.hasActiveAttackTarget() &&
				ModTags.is(source.getDirectEntity(), ModTags.GUARDIAN_BEAM_INTERRUPTING_PROJECTILES)) {
			self.setTarget(null);
		}
	}
}
