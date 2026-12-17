package me.pajic.rearm.mixin.client.mob;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import me.pajic.rearm.ReArm;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuardianRenderer.class)
public class GuardianRendererMixin {

	@ModifyVariable(
			method = "vertex",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 0
	)
	private static float thinBeamX(float x, @Local(argsOnly = true) PoseStack.Pose pose, @Local(argsOnly = true, ordinal = 1) float y) {
		return x * rearm$beamWidthFactor(pose, y);
	}

	@ModifyVariable(
			method = "vertex",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 2
	)
	private static float thinBeamZ(float z, @Local(argsOnly = true) PoseStack.Pose pose, @Local(argsOnly = true, ordinal = 1) float y) {
		return z * rearm$beamWidthFactor(pose, y);
	}

	@Unique
	private static float rearm$beamWidthFactor(PoseStack.Pose pose, float y) {
		if (!ReArm.CONFIG.mobs.thinnerGuardianBeams.get()) return 1.0F;
		float thinningDistance = ReArm.CONFIG.mobs.guardianBeamThinningDistance.get();
		float distance = pose.pose().transformPosition(0.0F, y, 0.0F, new Vector3f()).length();
		if (distance >= thinningDistance) return 1.0F;
		float minWidth = ReArm.CONFIG.mobs.guardianBeamMinWidth.get();
		return minWidth + (1.0F - minWidth) * distance / thinningDistance;
	}
}
