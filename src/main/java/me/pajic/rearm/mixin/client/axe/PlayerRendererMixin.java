package me.pajic.rearm.mixin.client.axe;

//? <26.1 {

/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import me.pajic.rearm.ability.CripplingThrowAbility;
import me.pajic.rearm.util.CompatFlags;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

    @ModifyExpressionValue(
            method = "getArmPose",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/UseAnim;"
            )
    )
    private static UseAnim axe_throwArmPose(UseAnim original, @Local ItemStack itemStack) {
        if (CompatFlags.HOLD_MY_ITEMS_LOADED && CripplingThrowAbility.isThrowableAxe(itemStack)) return UseAnim.SPEAR;
        return original;
    }
}
*///?}
