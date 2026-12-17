package me.pajic.rearm.renderer;

import me.pajic.rearm.ReArm;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//~ if <26.1 'item.equipment.trim.ArmorTrim' -> 'item.armortrim.ArmorTrim'
import net.minecraft.world.item.equipment.trim.ArmorTrim;
//? >=26.3 {
import net.minecraft.world.item.equipment.trim.TrimMaterials;
//?} else {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
*///?}
//? >=26.1 && <26.3
//import net.minecraft.world.item.equipment.EquipmentAssets;
//? <26.1
//import net.minecraft.world.item.ArmorMaterials;

public class ShieldTrims {

    private static final List<String> PATTERNS = List.of(
            "bolt", "coast", "dune", "eye", "flow", "host", "raiser", "rib", "sentry",
            "shaper", "silence", "snout", "spire", "tide", "vex", "ward", "wayfinder", "wild"
    );

    public static @Nullable Identifier texture(ArmorTrim trim) {
        Identifier pattern = trim.pattern().value().assetId();
        if (!pattern.getNamespace().equals("minecraft") || !PATTERNS.contains(pattern.getPath())) return null;
        return ReArm.id("trims/entity/shield/" + pattern.getPath());
    }

    //? >=26.3 {
    public static Identifier palette(ArmorTrim trim) {
        return trim.material().is(TrimMaterials.NETHERITE)
                ? Identifier.withDefaultNamespace("trim/netherite_darker")
                : trim.material().value().paletteId();
    }
    //?} else {
    /*private static final String PALETTE_DIRECTORY = "trims/color_palettes/";

    public static @Nullable Identifier sprite(ArmorTrim trim) {
        Identifier texture = texture(trim);
        String palette = palette(trim);
        if (texture == null || !palettes().contains(palette)) return null;
        return texture.withSuffix("_" + palette);
    }

    public static JsonObject atlasSource() {
        JsonArray textures = new JsonArray();
        PATTERNS.forEach(pattern -> textures.add(ReArm.id("trims/entity/shield/" + pattern).toString()));
        JsonObject permutations = new JsonObject();
        palettes().forEach(palette -> permutations.addProperty(palette, Identifier.withDefaultNamespace(PALETTE_DIRECTORY + palette).toString()));
        JsonObject source = new JsonObject();
        source.addProperty("type", "minecraft:paletted_permutations");
        source.add("textures", textures);
        source.addProperty("palette_key", Identifier.withDefaultNamespace(PALETTE_DIRECTORY + "trim_palette").toString());
        source.add("permutations", permutations);
        return source;
    }
    *///?}

    //? >=26.1 && <26.3 {
    /*private static List<String> palettes() {
        return List.of(
                "amethyst", "copper", "copper_darker", "diamond", "diamond_darker", "emerald", "gold", "gold_darker",
                "iron", "iron_darker", "lapis", "netherite", "netherite_darker", "quartz", "redstone", "resin"
        );
    }

    private static String palette(ArmorTrim trim) {
        return trim.material().value().assets().assetId(EquipmentAssets.NETHERITE).suffix();
    }
    *///?}

    //? <26.1 {
    /*private static List<String> palettes() {
        return List.of(
                "amethyst", "copper", "diamond", "diamond_darker", "emerald", "gold", "gold_darker",
                "iron", "iron_darker", "lapis", "netherite", "netherite_darker", "quartz", "redstone"
        );
    }

    private static String palette(ArmorTrim trim) {
        return trim.material().value().overrideArmorMaterials().getOrDefault(ArmorMaterials.NETHERITE, trim.material().value().assetName());
    }
    *///?}
}
