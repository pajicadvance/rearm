package me.pajic.rearm.mixin.client;

import me.pajic.rearm.ReArm;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PackSelectionModel.class)
public class PackSelectionModelMixin {

    @Shadow @Final private List<Pack> selected;
    @Shadow @Final private List<Pack> unselected;

    @Inject(
            method = "findNewPacks",
            at = @At("TAIL")
    )
    private void hideModPacks(CallbackInfo ci) {
        selected.removeIf(PackSelectionModelMixin::rearm$isModPack);
        unselected.removeIf(PackSelectionModelMixin::rearm$isModPack);
    }

    @Unique
    private static boolean rearm$isModPack(Pack pack) {
        String id = pack.getId();
        return id.startsWith(ReArm.MOD_ID + ":") || id.startsWith("mod/" + ReArm.MOD_ID + ":");
    }
}
