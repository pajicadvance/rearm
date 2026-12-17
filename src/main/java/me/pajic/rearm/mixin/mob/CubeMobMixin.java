package me.pajic.rearm.mixin.mob;

import me.pajic.rearm.extension.CubeMobExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.2 'cubemob.AbstractCubeMob' -> 'Slime'
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;

//~ if <26.2 'AbstractCubeMob' -> 'Slime'
@Mixin(AbstractCubeMob.class)
public class CubeMobMixin implements CubeMobExtension {

	@Shadow public float targetSquish;

	@Unique private int rearm$jumpWindupTicks;
	@Unique private int rearm$jumpWindupDuration;

	@Override
	public void rearm$startJumpWindup(int ticks) {
		rearm$jumpWindupTicks = ticks;
		rearm$jumpWindupDuration = ticks;
	}

	@Inject(
			method = "tick",
			at = @At("TAIL")
	)
	private void holdJumpWindupSquish(CallbackInfo ci) {
		if (rearm$jumpWindupTicks > 0) {
			float progress = 1.0F - (float) --rearm$jumpWindupTicks / rearm$jumpWindupDuration;
			targetSquish = -0.3F - 0.4F * progress;
		}
	}
}
