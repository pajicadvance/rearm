package me.pajic.rearm.mixin.client.mob;

//? >=26.1 {

import me.pajic.rearm.extension.AttackAnimRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements AttackAnimRenderState {

	@Unique private float rearm$attackAnim;

	@Override
	public float rearm$getAttackAnim() {
		return rearm$attackAnim;
	}

	@Override
	public void rearm$setAttackAnim(float attackAnim) {
		rearm$attackAnim = attackAnim;
	}
}
//?}
