package me.pajic.rearm.mixin.client.axe;

//? >=26.1 {

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.rearm.ability.CripplingThrowAbility;
import me.pajic.rearm.util.CompatFlags;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {

    @ModifyExpressionValue(
            method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"
            )
    )
    private static ItemUseAnimation axe_throwArmPose(ItemUseAnimation original, @Local(argsOnly = true) ItemStack itemInHand) {
        if (CompatFlags.HOLD_MY_ITEMS_LOADED && CripplingThrowAbility.isThrowableAxe(itemInHand)) return ItemUseAnimation.TRIDENT;
        return original;
    }
}
//?}
