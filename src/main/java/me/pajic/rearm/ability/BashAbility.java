package me.pajic.rearm.ability;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import me.pajic.rearm.platform.MultiLoaderUtil;
import me.pajic.rearm.util.ModTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class BashAbility {

    public static final Identifier BASH_SIGNAL = ReArm.id("bash_signal");
    public static final Identifier BASH_COOLDOWN = ReArm.id("bash_cooldown");
	private static final Map<ServerPlayer, Long> BASH_READY_TIMES = new WeakHashMap<>();
	public static int clientCooldown = 0;
	public static int clientCooldownDuration = 0;

    public record C2SBashSignal() implements CustomPacketPayload {
        public static final Type<C2SBashSignal> TYPE = new Type<>(BASH_SIGNAL);
        public static final StreamCodec<RegistryFriendlyByteBuf, C2SBashSignal> CODEC = StreamCodec.unit(new C2SBashSignal());

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record S2CBashCooldown(int ticks) implements CustomPacketPayload {
        public static final Type<S2CBashCooldown> TYPE = new Type<>(BASH_COOLDOWN);
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CBashCooldown> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, S2CBashCooldown::ticks,
                S2CBashCooldown::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

	public static void handleCooldown(S2CBashCooldown payload) {
		clientCooldown = payload.ticks();
		clientCooldownDuration = payload.ticks();
	}

	public static void tickClientCooldown() {
		if (clientCooldown > 0) clientCooldown--;
	}

	public static float getClientCooldownPercent(ItemStack stack, float partialTick) {
		if (clientCooldown <= 0 || clientCooldownDuration <= 0 || !stack.is(ModTags.SHIELDS)) return 0;
		if (stack.getEnchantments().keySet().stream().noneMatch(enchantment -> enchantment.is(ReArmEnchantments.BASH))) return 0;
		return Math.clamp((clientCooldown - partialTick) / clientCooldownDuration, 0.0F, 1.0F);
	}

	public static void handleBash(ServerPlayer player) {
		if (ReArm.CONFIG.shield.enableBash.get()) {
            //~ if <26.1 'level()' -> 'serverLevel()'
			ServerLevel level = player.level();
			Long readyTime = BASH_READY_TIMES.get(player);
			if (readyTime != null && level.getGameTime() < readyTime) return;
			int bashLevel = EnchantmentHelper.getItemEnchantmentLevel(
					level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ReArmEnchantments.BASH),
					player.getUseItem()
			);
			if (bashLevel > 0 && player.isBlocking()) {
				double bashRange = ReArm.CONFIG.shield.bashBaseRange.get() + bashLevel * ReArm.CONFIG.shield.bashRangePerLevel.get();
				List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(bashRange, 1, bashRange))
						.stream().filter(livingEntity -> livingEntity != player).toList();
				if (!targets.isEmpty()) {
					DamageSource source = level.damageSources().playerAttack(player);
					float damage = ReArm.CONFIG.shield.bashBaseDamage.get() + bashLevel * ReArm.CONFIG.shield.bashDamagePerLevel.get();
					targets.forEach(entity -> {
						entity.knockback(
								ReArm.CONFIG.shield.bashBaseKnockback.get() + bashLevel * ReArm.CONFIG.shield.bashKnockbackPerLevel.get(),
								Mth.sin(player.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(player.getYRot() * (float) (Math.PI / 180.0))
								//? >26.1.2
								, source, damage, true
						);
                        //~ if <26.1 'hurtServer(level, ' -> 'hurt('
						entity.hurtServer(level, source, damage);
						level.sendParticles(
								ParticleTypes.CRIT, entity.getX(), entity.getY() + 0.5, entity.getZ(),
								8, 0.3, 0.3, 0.3, 0.2
						);
					});
					level.playSound(
							null, player.getOnPos(), SoundEvents.SHIELD_BLOCK/*? >=26.1 {*/.value()/*?}*/,
							SoundSource.PLAYERS, 1.0F, 0.2F + level.getRandom().nextFloat() * 0.3F
					);
                    //~ if <26.1 'lookupOrThrow' -> 'registryOrThrow' {
					level.registryAccess().lookupOrThrow(Registries.ITEM).getTagOrEmpty(ModTags.SHIELDS).forEach(item ->
							level.registryAccess().lookupOrThrow(Registries.ITEM).getResourceKey(item.value()).ifPresent(key ->
                                    //~ if <26.1 'key.location()' -> 'item.value()'
                                    //~ if <26.1 'key.identifier()' -> 'item.value()'
									player.getCooldowns().addCooldown(key.identifier(), ReArm.CONFIG.shield.bashShieldCooldown.get() * 20)
							)
					);
                    //~}
					int cooldown = ReArm.CONFIG.shield.bashCooldown.get() * 20;
					BASH_READY_TIMES.put(player, level.getGameTime() + cooldown);
					if (cooldown > 0) MultiLoaderUtil.INSTANCE.sendToClient(player, new S2CBashCooldown(cooldown));
					player.getUseItem().hurtAndBreak(
							targets.size(), player,
							player.getMainHandItem().is(player.getUseItem().getItem()) ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND
					);
					player.stopUsingItem();
				}
			}
		}
	}
}
