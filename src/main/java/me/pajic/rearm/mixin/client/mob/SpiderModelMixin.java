package me.pajic.rearm.mixin.client.mob;

import me.pajic.rearm.renderer.MobAttackAnimations;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.1 'monster.spider.SpiderModel' -> 'SpiderModel'
import net.minecraft.client.model.monster.spider.SpiderModel;

//? >=26.1 {
import me.pajic.rearm.extension.AttackAnimRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Entity;
*///?}

@Mixin(SpiderModel.class)
public class SpiderModelMixin {

	@Shadow @Final private ModelPart head;
	@Shadow @Final private ModelPart rightMiddleFrontLeg;
	@Shadow @Final private ModelPart leftMiddleFrontLeg;
	@Shadow @Final private ModelPart rightFrontLeg;
	@Shadow @Final private ModelPart leftFrontLeg;

	//? >=26.1 {
	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)V",
			at = @At("TAIL")
	)
	private void animateAttack(LivingEntityRenderState state, CallbackInfo ci) {
		float attackAnim = ((AttackAnimRenderState) state).rearm$getAttackAnim();
	//?} else {
	/*@Inject(
			method = "setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V",
			at = @At("TAIL")
	)
	private void animateAttack(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		float attackAnim = ((EntityModel<?>) (Object) this).attackTime;
	*///?}
		MobAttackAnimations.animateSpider(attackAnim, head, rightFrontLeg, leftFrontLeg, rightMiddleFrontLeg, leftMiddleFrontLeg);
	}
}
