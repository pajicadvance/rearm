package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.extension.AttributeOverrideHolder;
import me.pajic.rearm.extension.CubeMobExtension;
import me.pajic.rearm.mob.AttributeOverrides;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(LivingEntity.class)
public class LivingEntityMixin implements AttributeOverrideHolder {

	@Unique private int rearm$attributeOverrideGeneration = -1;
	@Unique private Set<Holder<Attribute>> rearm$overriddenAttributes = Set.of();

	@Override
	public int rearm$getAttributeOverrideGeneration() {
		return rearm$attributeOverrideGeneration;
	}

	@Override
	public void rearm$setAttributeOverrideGeneration(int generation) {
		rearm$attributeOverrideGeneration = generation;
	}

	@Override
	public Set<Holder<Attribute>> rearm$getOverriddenAttributes() {
		return rearm$overriddenAttributes;
	}

	@Override
	public void rearm$setOverriddenAttributes(Set<Holder<Attribute>> attributes) {
		rearm$overriddenAttributes = attributes;
	}

	@Inject(
			method = "<init>",
			at = @At("TAIL")
	)
	private void applyAttributeOverrides(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide()) AttributeOverrides.applyProvisionally(self);
	}

	@Inject(
			method = "readAdditionalSaveData",
			at = @At("TAIL")
	)
	private void reapplyAttributeOverrides(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide()) AttributeOverrides.apply(self, AttributeOverrides.HealthMode.CLAMP);
	}

	@Inject(
			method = "baseTick",
			at = @At("HEAD")
	)
	private void refreshAttributeOverrides(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!self.level().isClientSide()) AttributeOverrides.tick(self);
	}

	@WrapMethod(method = "handleEntityEvent")
	private void handleCubeMobJumpWindup(byte id, Operation<Void> original) {
		if (id == MobTweaks.CUBE_MOB_JUMP_WINDUP_EVENT && this instanceof CubeMobExtension cubeMob) {
			cubeMob.rearm$startJumpWindup(ReArm.CONFIG.mobs.slimeJumpTelegraphDelay.get());
		} else {
			original.call(id);
		}
	}

	@Inject(
			//~ if <26.1 'blockedByItem' -> 'blockedByShield'
			method = "blockedByItem",
			at = @At("HEAD")
	)
	private void startHeavyHitterRecoveryOnBlock(CallbackInfo ci) {
		if ((Object) this instanceof Mob mob) MobTweaks.startRecoveryIfHeavy(mob);
	}
}
