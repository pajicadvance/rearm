package me.pajic.rearm.mixin.client.shield;

//? <26.1 {

/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.rearm.item.ReArmItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.pajic.rearm.renderer.RendererConstants;
import me.pajic.rearm.renderer.ShieldTrims;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityWithoutLevelRenderer.class)
public class BlockEntityWithoutLevelRendererMixin {

    @Shadow @Final private ShieldModel shieldModel;

    @ModifyExpressionValue(
            method = "renderByItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z",
                    ordinal = 0
            )
    )
    private boolean extendShieldCheck(boolean original, @Local(argsOnly = true) ItemStack stack) {
        return original || stack.is(ReArmItems.NETHERITE_SHIELD);
    }

    @ModifyExpressionValue(
            method = "renderByItem",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/resources/model/ModelBakery;SHIELD_BASE:Lnet/minecraft/client/resources/model/Material;"
            )
    )
    private Material handleModShieldBase(Material original, @Local(argsOnly = true) ItemStack stack) {
        return stack.is(ReArmItems.NETHERITE_SHIELD) ? RendererConstants.NETHERITE_SHIELD_BASE : original;
    }

    @ModifyExpressionValue(
            method = "renderByItem",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/resources/model/ModelBakery;NO_PATTERN_SHIELD:Lnet/minecraft/client/resources/model/Material;"
            )
    )
    private Material handleModShieldNoPattern(Material original, @Local(argsOnly = true) ItemStack stack) {
        return stack.is(ReArmItems.NETHERITE_SHIELD) ? RendererConstants.NO_PATTERN_NETHERITE_SHIELD : original;
    }

    @Inject(
            method = "renderByItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
            )
    )
    private void renderShieldTrim(
            ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight, int packedOverlay, CallbackInfo ci
    ) {
        if (!stack.is(ReArmItems.NETHERITE_SHIELD)) return;
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null) return;
        Identifier sprite = ShieldTrims.sprite(trim);
        if (sprite == null) return;
        if (bufferSource instanceof MultiBufferSource.BufferSource source) {
            source.endLastBatch();
            source.endBatch(Sheets.shieldSheet());
        }
        VertexConsumer consumer = new Material(RendererConstants.NETHERITE_SHIELD_SHEET, sprite).sprite().wrap(
                bufferSource.getBuffer(RenderType.entityCutoutNoCull(RendererConstants.NETHERITE_SHIELD_SHEET))
        );
        shieldModel.plate().render(poseStack, consumer, packedLight, packedOverlay);
    }
}
*///?}
