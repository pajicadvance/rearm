package me.pajic.rearm.extension;

import net.minecraft.world.entity.LivingEntity;

public interface MobExtension {
	void rearm$scheduleAttack(LivingEntity target, int delay);
	void rearm$startRecovery(int ticks);
	boolean rearm$isAttackLocked();
}
