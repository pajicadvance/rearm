package me.pajic.rearm.renderer;

import me.pajic.rearm.ReArm;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;

public class MobAttackAnimations {

	public static float strength(float attackAnim) {
		if (attackAnim <= 0.0F || !ReArm.CONFIG.mobs.meleeTelegraphing.get()) return 0.0F;
		return Mth.sin(attackAnim * (float) Math.PI);
	}

	public static void animateSpider(
			float attackAnim, ModelPart head,
			ModelPart rightFrontLeg, ModelPart leftFrontLeg,
			ModelPart rightMiddleFrontLeg, ModelPart leftMiddleFrontLeg
	) {
		float strength = strength(attackAnim);
		if (strength == 0.0F) return;
		float lift = strength * 0.9F;
		float reach = strength * 0.4F;
		rightFrontLeg.zRot += lift;
		leftFrontLeg.zRot -= lift;
		rightFrontLeg.yRot -= reach;
		leftFrontLeg.yRot += reach;
		rightMiddleFrontLeg.zRot += lift * 0.5F;
		leftMiddleFrontLeg.zRot -= lift * 0.5F;
		head.xRot -= strength * 0.3F;
	}

	public static float segmentLift(float strength, int segment, int liftedSegments, float lift) {
		if (segment >= liftedSegments) return 0.0F;
		return strength * lift * (liftedSegments - segment) / liftedSegments;
	}

	public static void offsetPart(ModelPart part, float lift, float lunge) {
		PartPose initialPose = part.getInitialPose();
		//? >=26.1 {
		part.y = initialPose.y() - lift;
		part.z = initialPose.z() - lunge;
		//?} else {
		/*part.y = initialPose.y - lift;
		part.z = initialPose.z - lunge;
		*///?}
	}
}
