package me.pajic.rearm.mixin.client.shield;

//? >=26.1 {

import com.mojang.serialization.MapCodec;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.renderer.NetheriteShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? >=26.4-pre-1 {
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
//?} else {
/*import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}

@Mixin(SpecialModelRenderers.class)
public class SpecialModelRenderersMixin {

    //? <26.4-pre-1 {
    /*@SuppressWarnings("rawtypes")
	@Shadow @Final /^? fabric {^/public/^?} else {^//^private^//^?}^/ static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked>> ID_MAPPER;
    *///?}

    @Inject(
            method = "bootstrap",
            at = @At("TAIL")
    )
    //? >=26.4-pre-1 {
    private static void addNetheriteShieldRenderer(WritableRegistry<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> registry, CallbackInfo ci) {
        Registry.register(registry, ReArm.id("netherite_shield"), NetheriteShieldSpecialRenderer.Unbaked.MAP_CODEC);
    }
    //?} else {
    /*private static void addNetheriteShieldRenderer(CallbackInfo ci) {
        ID_MAPPER.put(ReArm.id("netherite_shield"), NetheriteShieldSpecialRenderer.Unbaked.MAP_CODEC);
    }
    *///?}
}
//?}
