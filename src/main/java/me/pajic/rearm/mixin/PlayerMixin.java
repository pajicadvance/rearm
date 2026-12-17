package me.pajic.rearm.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.CriticalCounterAbility;
import me.pajic.rearm.extension.ParryingEntity;
import me.pajic.rearm.util.ModTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

//? >=26.1 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.BlocksAttacks;
//?}

@SuppressWarnings("ConstantConditions")
@Mixin(value = Player.class, priority = 250)
public abstract class PlayerMixin extends LivingEntity {

    @Shadow public abstract @NotNull ItemStack getWeaponItem();
    @Shadow public abstract double entityInteractionRange();

    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @SuppressWarnings("resource")
	//? >=26.1 && neoforge {
	/*@ModifyArg(
			method = "doSweepAttack(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;FLnet/minecraft/world/phys/AABB;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
			),
			index = 1
	)
	*///?} else {
    @ModifyExpressionValue(
            //~ if <26.1 'doSweepAttack' -> 'attack'
            method = "doSweepAttack",
            at = @At(
                    value = "INVOKE",
                    //? fabric
                    target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"
                    //? neoforge
                    //target = "Lnet/minecraft/world/item/ItemStack;getSweepHitBox(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/AABB;"
            )
    )
	//?}
    private AABB sweepingEdge_increaseAttackRadius(AABB original) {
        if (ReArm.CONFIG.sword.improvedSweepingEdge.get()) {
            int sweepingEdgeLevel = rearm$getSweepingEdgeLevel();
            if (sweepingEdgeLevel > 0) return original.inflate(sweepingEdgeLevel, (double) sweepingEdgeLevel / 4, sweepingEdgeLevel);
        }
		return original;
	}

    @ModifyExpressionValue(
            //? <26.1 {
            /*method = "attack",
            *///?} else fabric {
            method = "doSweepAttack",
            //?} else {
            /*method = "doSweepAttack(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;FLnet/minecraft/world/phys/AABB;)V",
            *///?}
            at = @At(
                    //? fabric {
                    value = "CONSTANT",
                    args = "doubleValue=9.0"
                    //?} else {
                    /*value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;entityInteractionRange()D"
                    *///?}
            )
    )
    private double sweepingEdge_increaseRange(double original) {
        if (ReArm.CONFIG.sword.improvedSweepingEdge.get()) {
            int sweepingEdgeLevel = rearm$getSweepingEdgeLevel();
            //? fabric {
            return Mth.square(Math.sqrt(original) + sweepingEdgeLevel);
            //?} else {
            /*return original + sweepingEdgeLevel;
            *///?}
        }
        return original;
    }

    @ModifyExpressionValue(
            //? <26.1 {
            /*method = "attack",
            *///?} else fabric {
            method = "doSweepAttack",
            //?} else {
            /*method = "doSweepAttack(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;FLnet/minecraft/world/phys/AABB;)V",
            *///?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
            )
    )
    private <T extends Entity> List<T> sweepingEdge_countHitEntities(
            List<T> original, @Local(argsOnly = true) Entity target, @Share("hitCount") LocalIntRef hitCount
    ) {
        if (ReArm.CONFIG.sword.improvedSweepingEdge.get()) {
            //? fabric {
            double range = 3.0 + rearm$getSweepingEdgeLevel();
            //?} else {
            /*double range = entityInteractionRange() + rearm$getSweepingEdgeLevel();
            *///?}
            double rangeSqr = range * range;
            hitCount.set((int) original.stream().filter(entity ->
                    entity != this &&
                    entity != target &&
                    !isAlliedTo(entity) &&
                    !(entity instanceof ArmorStand armorStand && armorStand.isMarker()) &&
                    distanceToSqr(entity) < rangeSqr
            ).count());
        }
        return original;
    }

    @ModifyArg(
			//? <26.1 {
            /*method = "attack",
            *///?} else fabric {
            method = "doSweepAttack",
            //?} else {
            /*method = "doSweepAttack(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;FLnet/minecraft/world/phys/AABB;)V",
            *///?}
            at = @At(
                    value = "INVOKE",
                    //~ if <26.1 'hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z' -> 'hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z'
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            ),
            //~ if <26.1 '2' -> '1'
            index = 2
    )
    private float sweepingEdge_increaseDamage(
            float damage, @Share("hitCount") LocalIntRef hitCount, @Local(ordinal = 2) float sweepDamage
    ) {
        if (ReArm.CONFIG.sword.improvedSweepingEdge.get()) {
            float additionalDamage = ReArm.CONFIG.sword.sweepingEdgeAdditionalDamagePerMob.get() *
                    Math.min(hitCount.get(), ReArm.CONFIG.sword.maxMobAmountUsedForDamageIncrease.get());
            return damage + additionalDamage * sweepDamage;
        }
        return damage;
    }

    @Unique
    private int rearm$getSweepingEdgeLevel() {
        return EnchantmentHelper.getItemEnchantmentLevel(
                level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SWEEPING_EDGE),
                getWeaponItem()
        );
    }

    @ModifyVariable(
			method = "attack",
			at = @At("STORE"),
			ordinal = 2
	)
    private boolean criticalCounter_critOnlyIfCriticalCounter(boolean criticalAttack) {
        if (
                (Player) (Object) this instanceof ServerPlayer serverPlayer &&
                CriticalCounterAbility.canCounter(getWeaponItem())
        ) {
            return CriticalCounterAbility.isCounterActive(serverPlayer) ||
					(CriticalCounterAbility.canVanillaCrit(getWeaponItem()) && criticalAttack);
        }
        return criticalAttack;
    }

    //? <26.1 {
    /*@WrapMethod(method = "hurtCurrentlyUsedShield")
    private void criticalCounter_startTimer(float damageAmount, Operation<Void> original) {
        original.call(damageAmount);
        if (
                !useItem.isEmpty() &&
                (Player) (Object) this instanceof ServerPlayer serverPlayer &&
                CriticalCounterAbility.canCounter(getWeaponItem())
        ) {
            CriticalCounterAbility.startCounter(serverPlayer);
        }
    }
    *///?}

    @SuppressWarnings("resource")
    @ModifyExpressionValue(
            method = "getProjectile",
            at = @At(
                    //? (fabric && <26.1) || (neoforge && <26.3) {
                    /*value = "FIELD",
                    target = "Lnet/minecraft/world/entity/player/Abilities;instabuild:Z",
                    opcode = Opcodes.GETFIELD
                    *///?}
                    //? (fabric && >=26.1) || (neoforge && >=26.3) {
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z"
                    //?}
            )
    )
    private boolean infinityFix(boolean original, @Local(argsOnly = true) ItemStack heldWeapon) {
        if (ReArm.CONFIG.tweaks.infinityFix.get()) {
            int infinityLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY),
					heldWeapon
            );
            return original || infinityLevel > 0;
        }
        return original;
    }

	@Inject(
			//~ if <26.1 'blockUsingItem' -> 'blockUsingShield'
			method = "blockUsingItem",
			at = @At("TAIL")
	)
	private void disableShieldOnExplosion(CallbackInfo ci, @Local(argsOnly = true) LivingEntity attacker) {
		if (!ReArm.CONFIG.mobs.explosionsDisableShields.get() || !ModTags.is(attacker, ModTags.SHIELD_DISABLING_EXPLOSION_SOURCES)) return;
		rearm$disableShield(rearm$parriedDisableTime(ReArm.CONFIG.mobs.explosionShieldDisableTime.get()));
	}

	//? >=26.1 {
	@ModifyExpressionValue(
			method = "blockUsingItem",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;getSecondsToDisableBlocking()F"
			)
	)
	private float shortenParriedShieldDisable(float original) {
		return rearm$parriedDisableTime(original);
	}
	//?} else {
	/*@WrapOperation(
			method = "blockUsingShield",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Player;disableShield()V"
			)
	)
	private void shortenParriedShieldDisable(Player instance, Operation<Void> original) {
		if (((ParryingEntity) this).rearm$isParrying()) rearm$disableShield(rearm$parriedDisableTime(5.0F));
		else original.call(instance);
	}
	*///?}

	@Unique
	private float rearm$parriedDisableTime(float seconds) {
		return ((ParryingEntity) this).rearm$isParrying() ? Math.min(seconds, ReArm.CONFIG.shield.parryShieldDisableTime.get()) : seconds;
	}

	@Unique
	private void rearm$disableShield(float seconds) {
		Player self = (Player) (Object) this;
		ItemStack stack = self.getUseItem();
		if (seconds <= 0.0F || stack.isEmpty()) return;
		//? >=26.1 {
		BlocksAttacks blocksAttacks = stack.get(DataComponents.BLOCKS_ATTACKS);
		if (blocksAttacks != null && self.level() instanceof ServerLevel level) blocksAttacks.disable(level, self, seconds, stack);
		//?} else {
		/*self.getCooldowns().addCooldown(stack.getItem(), Math.round(seconds * 20));
		self.stopUsingItem();
		self.level().broadcastEntityEvent(self, (byte) 30);
		*///?}
	}
}
