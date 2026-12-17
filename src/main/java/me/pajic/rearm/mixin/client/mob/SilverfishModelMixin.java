package me.pajic.rearm.mixin.client.mob;

import me.pajic.rearm.renderer.MobAttackAnimations;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.1 'monster.silverfish.SilverfishModel' -> 'SilverfishModel'
import net.minecraft.client.model.monster.silverfish.SilverfishModel;

//? >=26.1 {
import me.pajic.rearm.extension.AttackAnimRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Entity;
*///?}

@Mixin(SilverfishModel.class)
public class SilverfishModelMixin {

	@Shadow @Final private ModelPart[] bodyParts;
	@Shadow @Final private ModelPart[] bodyLayers;

	//? >=26.1 {
	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)V",
			at = @At("TAIL")
	)
	private void animateAttack(EntityRenderState state, CallbackInfo ci) {
		float attackAnim = state instanceof AttackAnimRenderState attackState ? attackState.rearm$getAttackAnim() : 0.0F;
	//?} else {
	/*@Inject(
			method = "setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V",
			at = @At("TAIL")
	)
	private void animateAttack(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		float attackAnim = ((EntityModel<?>) (Object) this).attackTime;
	*///?}
		float strength = MobAttackAnimations.strength(attackAnim);
		float lunge = strength * 2.0F;
		for (int i = 0; i < bodyParts.length; i++) {
			MobAttackAnimations.offsetPart(bodyParts[i], MobAttackAnimations.segmentLift(strength, i, 3, 3.0F), lunge);
		}
		MobAttackAnimations.offsetPart(bodyLayers[0], MobAttackAnimations.segmentLift(strength, 2, 3, 3.0F), lunge);
		MobAttackAnimations.offsetPart(bodyLayers[1], MobAttackAnimations.segmentLift(strength, 4, 3, 3.0F), lunge);
		MobAttackAnimations.offsetPart(bodyLayers[2], MobAttackAnimations.segmentLift(strength, 1, 3, 3.0F), lunge);
	}
}
