package me.pajic.rearm.mixin.compat.lodestone;

//? neoforge && <26.1 {

/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@IfModLoaded(value = "lodestone", maxVersion = "1.8.3", maxInclusive = false)
@Mixin(targets = "team.lodestar.lodestone.handlers.LodestoneAttributeEventHandler")
public class LodestoneAttributeEventHandlerMixin {

    @WrapOperation(
            method = "processAttributes",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/event/entity/living/LivingDamageEvent$Pre;getOriginalDamage()F"
            )
    )
    private static float keepDamageReductions(LivingDamageEvent.Pre event, Operation<Float> original) {
        return event.getNewDamage();
    }
}
*///?}
