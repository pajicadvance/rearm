package me.pajic.rearm.assets;

import me.pajic.rearm.ReArm;

import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

public class ModAssetPacks {

    private static final Map<String, BooleanSupplier> PACKS = Map.of(
            "melee_protection", () -> ReArm.CONFIG.protection.meleeProtection.get(),
            "elemental_protection", () -> ReArm.CONFIG.protection.elementalProtection.get(),
            "multishot_description", () -> ReArm.CONFIG.bow.improvedMultishot.get(),
            "piercing_description", () -> ReArm.CONFIG.crossbow.improvedPiercing.get(),
            "sweeping_edge_description", () -> ReArm.CONFIG.sword.improvedSweepingEdge.get(),
            "infinity_description", () -> ReArm.CONFIG.tweaks.infinityFix.get(),
            "power_description", () -> ReArm.CONFIG.crossbow.acceptPower.get()
    );

    public static Stream<String> getPacks() {
        return PACKS.entrySet().stream().filter(entry -> entry.getValue().getAsBoolean()).map(Map.Entry::getKey);
    }
}
