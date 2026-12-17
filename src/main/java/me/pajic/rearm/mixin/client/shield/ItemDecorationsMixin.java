package me.pajic.rearm.mixin.client.shield;

import me.pajic.rearm.ability.BashAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? <26.1 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderType;
*///?}

@Mixin(GuiGraphicsExtractor.class)
public class ItemDecorationsMixin {

    @Unique private static final int BASH_COOLDOWN_COLOR = 0x80FF4A3A;

    @Shadow @Final private Minecraft minecraft;

    //? >=26.1 {
    @Inject(
            method = "itemCooldown",
            at = @At("TAIL")
    )
    private void bash_renderCooldown(ItemStack itemStack, int x, int y, CallbackInfo ci) {
        rearm$renderBashCooldown(itemStack, x, y);
    }
    //?} else {
    /*@Inject(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
            )
    )
    private void bash_renderCooldown(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        rearm$renderBashCooldown(stack, x, y);
    }
    *///?}

    @Unique
    private void rearm$renderBashCooldown(ItemStack stack, int x, int y) {
        //~ if <26.1 'getDeltaTracker()' -> 'getTimer()'
        float cooldown = BashAbility.getClientCooldownPercent(stack, minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        if (cooldown > 0) {
            int top = y + Mth.floor(16.0F * (1.0F - cooldown));
            int bottom = top + Mth.ceil(16.0F * cooldown);
            //? >=26.1 {
            ((GuiGraphicsExtractor) (Object) this).fill(x, top, x + 16, bottom, BASH_COOLDOWN_COLOR);
            //?} else
            /*((GuiGraphicsExtractor) (Object) this).fill(RenderType.guiOverlay(), x, top, x + 16, bottom, BASH_COOLDOWN_COLOR);*/
        }
    }
}
