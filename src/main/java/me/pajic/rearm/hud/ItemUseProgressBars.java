package me.pajic.rearm.hud;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.item.ReArmItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

//? >=26.4-pre-1 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=26.1 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

public class ItemUseProgressBars {

	public static final Set<ItemUseProgressBar> BARS = Arrays.stream(ItemUseProgressBarType.values())
			.map(ItemUseProgressBar::new)
			.collect(Collectors.toUnmodifiableSet());

	private static final Identifier BACKGROUND_TIMED = Identifier.withDefaultNamespace("hud/jump_bar_background");
	private static final Identifier PROGRESS_TIMED = ReArm.id("hud/bow_charge_bar_progress");
	private static final Identifier PERFECT_SHOT = ReArm.id("hud/bow_charge_bar_perfect_shot");
	private static final Identifier BACKGROUND = ReArm.id("hud/item_progress_bar_background");
	private static final Identifier PROGRESS = ReArm.id("hud/item_progress_bar_progress");
	private static final Identifier CHARGED = ReArm.id("hud/item_progress_bar_charged");
	//? >=26.4-pre-1 {
	private static final GuiPipeline PIPELINE = GuiPipeline.TEXTURED;
	//?} else if >=26.1 {
	/*private static final RenderPipeline PIPELINE = RenderPipelines.GUI_TEXTURED;
	*///?}

	public static class ItemUseProgressBar {
		private final Minecraft minecraft;
		private final ItemUseProgressBarType type;
		private final Identifier id;

		private ItemUseProgressBar(ItemUseProgressBarType type) {
			minecraft = Minecraft.getInstance();
			this.type = type;
			id = ReArm.id("item_progress_bar_" + type.name().toLowerCase(Locale.ROOT));
		}

        //~ if <26.1 'graphics.blitSprite(PIPELINE, ' -> 'graphics.blitSprite(' {
		public void extractBackground(@NotNull final GuiGraphicsExtractor graphics) {
			if (minecraft.player != null && type.renderCondition.test(minecraft.player.getUseItem())) {
				int left = (minecraft.getWindow().getGuiScaledWidth() - 182) / 2;
				int top = minecraft.getWindow().getGuiScaledHeight() - 24 - 5;
				int useTime = minecraft.player.getTicksUsingItem();
				int maxUseTime = type.duration.applyAsInt(minecraft.player);
                graphics.blitSprite(PIPELINE, type.isTimed ? BACKGROUND_TIMED : BACKGROUND, left, top, 182, 5);
				int progress = Math.min(Mth.lerpDiscrete((float) useTime / maxUseTime, 0, 182), 182);
				int mod = (useTime - maxUseTime) % 10;
				if (progress == 182 && mod < 5) {
                    graphics.blitSprite(PIPELINE, CHARGED, left, top, 182, 5);
				} else if (progress > 0 && type.isTimed) {
					int perfectShotStart = getPerfectShotStart();
					int normalProgress = Math.min(progress, perfectShotStart);
					if (normalProgress > 0) {
                        graphics.blitSprite(PIPELINE, PROGRESS_TIMED, 182, 5, 0, 0, left, top, normalProgress, 5);
					}
					if (progress > perfectShotStart) {
                        graphics.blitSprite(PIPELINE, PERFECT_SHOT, 182, 5, perfectShotStart, 0, left + perfectShotStart, top, progress - perfectShotStart, 5);
					}
				} else if (progress > 0) {
                    graphics.blitSprite(PIPELINE, PROGRESS, 182, 5, 0, 0, left, top, progress, 5);
				}
			}
		}
        //~}

		private static int getPerfectShotStart() {
			if (!ReArm.CONFIG.bow.enablePerfectShot.get()) return 182;
			return Mth.lerpDiscrete(20F / (20 + ReArm.CONFIG.bow.perfectShotTimeframe.get()), 0, 182);
		}

		public Identifier getId() {
			return id;
		}

		public boolean equals(Object obj) {
			return obj instanceof ItemUseProgressBar bar && bar.id.equals(id);
		}
	}

	private enum ItemUseProgressBarType {
		BOW(true, stack -> ReArm.CONFIG.bow.chargeBar.get() && ReArmItems.isBow(stack), p -> ReArm.CONFIG.bow.enablePerfectShot.get() ? 20 + ReArm.CONFIG.bow.perfectShotTimeframe.get() : 20),
		CROSSBOW(false, stack -> ReArm.CONFIG.crossbow.chargeBar.get() && ReArmItems.isCrossbow(stack), p -> CrossbowItem.getChargeDuration(p.getUseItem(), p)),
		AXE(false, stack -> ReArm.CONFIG.axe.chargeBar.get() && stack.is(ItemTags.AXES), p -> 10),
		TRIDENT(false, stack -> ReArm.CONFIG.trident.chargeBar.get() && stack.is(Items.TRIDENT), p -> 10);

		private final boolean isTimed;
		private final Predicate<ItemStack> renderCondition;
		private final ToIntFunction<Player> duration;

		ItemUseProgressBarType(boolean isTimed, Predicate<ItemStack> renderCondition, ToIntFunction<Player> duration) {
			this.isTimed = isTimed;
			this.renderCondition = renderCondition;
			this.duration = duration;
		}
	}
}
