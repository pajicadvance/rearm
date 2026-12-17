package me.pajic.rearm.mixin.mob;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.util.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {

	@WrapMethod(method = "thunderHit")
	private void preventLightningDamage(ServerLevel level, LightningBolt lightningBolt, Operation<Void> original) {
        Entity self = (Entity) (Object) this;
		if (ReArm.CONFIG.mobs.lightningImmunity.get() && ModTags.is(self, ModTags.LIGHTNING_IMMUNE_MOBS)) return;
		original.call(level, lightningBolt);
	}
}
