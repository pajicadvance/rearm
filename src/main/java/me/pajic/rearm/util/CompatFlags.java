package me.pajic.rearm.util;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.platform.MultiLoaderUtil;

public class CompatFlags {

	public static final boolean APOTHEOSIS_LOADED = MultiLoaderUtil.INSTANCE.isModLoaded("apothic_attributes");
	public static final boolean PENCHANT_LOADED = MultiLoaderUtil.INSTANCE.isModLoaded("penchant");
	public static final boolean HOLD_MY_ITEMS_LOADED = MultiLoaderUtil.INSTANCE.isModLoaded("hmi_animations");

    public static boolean armorRebalanceActive() {
        return ReArm.CONFIG.armor.armorRebalance.get() && !APOTHEOSIS_LOADED;
    }
}
