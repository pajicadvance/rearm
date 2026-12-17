package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.mob.MobTweaks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {

	@WrapMethod(method = "broadcastEntityEvent")
	private void suppressDuplicateAttackAnimation(Entity entity, byte event, Operation<Void> original) {
		if (!MobTweaks.isSuppressedAttackEvent(entity, event)) original.call(entity, event);
	}
}
