package me.pajic.rearm.mixin.client.mob;

//? >=26.1 {

import me.pajic.rearm.extension.AttackAnimRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL")
	)
	private void extractAttackAnim(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
		//~ if <26.3 'getSwingAnimation' -> 'getAttackAnim'
		((AttackAnimRenderState) state).rearm$setAttackAnim(entity.getSwingAnimation(partialTicks));
	}
}
//?}
