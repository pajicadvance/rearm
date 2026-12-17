package me.pajic.rearm.mixin.client.mob;

import me.pajic.rearm.renderer.MobAttackAnimations;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.1 'monster.endermite.EndermiteModel' -> 'EndermiteModel'
import net.minecraft.client.model.monster.endermite.EndermiteModel;

//? >=26.1 {
import me.pajic.rearm.extension.AttackAnimRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Entity;
*///?}

@Mixin(EndermiteModel.class)
public class EndermiteModelMixin {

	@Shadow @Final private ModelPart[] bodyParts;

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
		float lunge = strength * 1.5F;
		for (int i = 0; i < bodyParts.length; i++) {
			MobAttackAnimations.offsetPart(bodyParts[i], MobAttackAnimations.segmentLift(strength, i, 2, 2.0F), lunge);
		}
	}
}
