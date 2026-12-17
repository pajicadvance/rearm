package me.pajic.rearm.renderer;

//? >=26.1 {

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;
//? >=26.3
import net.minecraft.client.resources.palette.PalettedTextureManager;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class NetheriteShieldSpecialRenderer extends ShieldSpecialRenderer {

    private final SpriteGetter sprites;
    private final ShieldModel model;

    public NetheriteShieldSpecialRenderer(SpriteGetter sprites, ShieldModel model) {
        super(sprites, model);
        this.sprites = sprites;
        this.model = model;
    }

	@Override
    public void submit(
            @Nullable DataComponentMap components,
            PoseStack poseStack,
            @NotNull SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
		BannerPatternLayers patterns = components != null
				? components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
				: BannerPatternLayers.EMPTY;
		DyeColor baseColor = components != null ? components.get(DataComponents.BASE_COLOR) : null;
		boolean hasPatterns = !patterns.layers().isEmpty() || baseColor != null;
        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        SpriteId base = hasPatterns ? RendererConstants.NETHERITE_SHIELD_BASE : RendererConstants.NO_PATTERN_NETHERITE_SHIELD;
        //? <26.3 {
		/*submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, lightCoords, overlayCoords, -1, base, this.sprites, outlineColor, null);
        *///?} else {
        if (hasFoil && !hasPatterns) {
            submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.entitySolidGlint(base.atlasLocation()), lightCoords, overlayCoords, -1, this.sprites.get(base), outlineColor);
        } else {
            submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, lightCoords, overlayCoords, -1, base, this.sprites, outlineColor);
        }
        //?}
		if (hasPatterns) {
			BannerRenderer.submitPatterns(
					this.sprites,
					poseStack,
					submitNodeCollector,
					lightCoords,
					overlayCoords,
					this.model,
					Unit.INSTANCE,
					false,
					Objects.requireNonNullElse(baseColor, DyeColor.WHITE),
					patterns
                    //? <26.3
					//, null
			);
            //? >=26.3 {
            if (hasFoil) {
                submitNodeCollector.order(patterns.layers().size() + 2).submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.patternedShieldGlint(), lightCoords, overlayCoords, -1, this.sprites.get(base), 0);
            }
            //?}
		}
        //? <26.3 {
		/*if (hasFoil) {
			submitNodeCollector.submitModel(
					this.model, Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, -1, this.sprites.get(base), 0, null
			);
		}
        *///?}
        ArmorTrim trim = components != null ? components.get(DataComponents.TRIM) : null;
        if (trim != null) submitTrim(trim, poseStack, submitNodeCollector.order(patterns.layers().size() + 3), lightCoords, overlayCoords);
        poseStack.popPose();
    }

    private void submitTrim(ArmorTrim trim, PoseStack poseStack, OrderedSubmitNodeCollector collector, int lightCoords, int overlayCoords) {
        Identifier texture = ShieldTrims.texture(trim);
        if (texture == null) return;
        //? >=26.3 {
        PalettedTextureManager.Handle handle = Minecraft.getInstance().getPalettedTextureManager().getOrPrepare(texture, ShieldTrims.palette(trim));
        collector.submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.armorTrim(handle.textureLocation(), false), lightCoords, overlayCoords, -1, handle, 0);
        //?} else {
        /*Identifier sprite = ShieldTrims.sprite(trim);
        if (sprite == null) return;
        collector.submitModel(
                this.model, Unit.INSTANCE, poseStack, RenderTypes.armorCutoutNoCull(RendererConstants.NETHERITE_SHIELD_SHEET), lightCoords, overlayCoords, -1,
                this.sprites.get(new SpriteId(RendererConstants.NETHERITE_SHIELD_SHEET, sprite)), 0, null
        );
        *///?}
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<DataComponentMap> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override @NotNull
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<DataComponentMap> bake(BakingContext context) {
            return new NetheriteShieldSpecialRenderer(
                    context.sprites(),
                    new ShieldModel(context.entityModelSet().bakeLayer(RendererConstants.NETHERITE_SHIELD_LAYER))
            );
        }
    }
}
//?}
