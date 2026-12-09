package me.pajic.rearm.platform.fabric;

//? fabric {

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.CooldownTracker;
import me.pajic.rearm.ability.CripplingThrowAbility;
import me.pajic.rearm.keybind.ReArmKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

//? >=26.1 {
import me.pajic.rearm.hud.ItemUseProgressBars;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.EntityRenderers;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
*///?}

//~ if <26.1 'keymapping.v1.KeyMappingHelper' -> 'keybinding.v1.KeyBindingHelper'
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

//~ if <26.1 'ThrownAxeRenderer' -> 'LegacyThrownAxeRenderer'
import me.pajic.rearm.renderer.ThrownAxeRenderer;

//? >=26.4-pre-1 {
import me.pajic.rearm.projectile.ThrownAxe;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//?}

@Entrypoint("client")
public class FabricClientEntrypoint implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ReArm.onInitializeClient();
        ClientTickEvents.END_CLIENT_TICK.register(CooldownTracker::onClientTick);
        //? >=26.1
        KeyMapping.Category.register(ReArm.id("keys"));
        //~ if <26.1 'KeyMappingHelper.registerKeyMapping' -> 'KeyBindingHelper.registerKeyBinding'
        KeyMappingHelper.registerKeyMapping(ReArmKeybinds.ACTION_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(ReArmKeybinds::onClientTick);
        //? >=26.4-pre-1 {
        EntityRendererProvider<ThrownAxe> axeRenderer = ThrownAxeRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(CripplingThrowAbility.AXE), axeRenderer);
        //?} else {
        /*//~ if <26.1 'ThrownAxeRenderer' -> 'LegacyThrownAxeRenderer'
        //~ if <26.1 'EntityRenderers' -> 'EntityRendererRegistry'
        EntityRenderers.register(CripplingThrowAbility.AXE, ThrownAxeRenderer::new);
        *///?}
        //? >=26.1 {
        ItemUseProgressBars.BARS.forEach(bar ->
                //~ if >=26.4-pre-1 '(graphics, dt) ->' -> 'graphics ->'
                HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR, bar.getId(), graphics -> bar.extractBackground(graphics))
        );
        //?}
    }
}
//?}
