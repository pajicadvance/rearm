package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.extension.LeapAtTargetGoalExtension;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Goal.class)
public class GoalMixin {

	@WrapMethod(method = "requiresUpdateEveryTick")
	private boolean updateLeapWindupEveryTick(Operation<Boolean> original) {
        LeapAtTargetGoalExtension ext = rearm$getExtClass();
        return ext != null && ext.rearm$isWindingUp() || original.call();
	}

	@Inject(
            method = "tick",
            at = @At("HEAD")
    )
	private void tickLeapWindup(CallbackInfo ci) {
        LeapAtTargetGoalExtension ext = rearm$getExtClass();
        if (ext != null) ext.rearm$tickWindup();
	}

	@Inject(
            method = "stop",
            at = @At("HEAD")
    )
	private void stopLeapWindup(CallbackInfo ci) {
        LeapAtTargetGoalExtension ext = rearm$getExtClass();
        if (ext != null) ext.rearm$stopWindup();
	}

    @Unique
    private LeapAtTargetGoalExtension rearm$getExtClass() {
        return (Object) this instanceof LeapAtTargetGoal goal ? (LeapAtTargetGoalExtension) goal : null;
    }
}
