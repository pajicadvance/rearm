package me.pajic.rearm.gametest.mixin;

import net.minecraft.world.entity.monster.Guardian;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Guardian.class)
public interface GuardianInvoker {

	@Invoker("setActiveAttackTarget")
	void rearm$setActiveAttackTarget(int entityId);
}
