package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.damagesource.ReArmDamageTypes;
import me.pajic.rearm.effect.ReArmEffects;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class BowTests {

	private static List<AbstractArrow> release(GameTestHelper helper, ServerPlayer player, ItemStack bow, int heldTicks) {
		Set<AbstractArrow> before = new HashSet<>(TestUtil.projectilesAround(helper, player, 4));
		player.setItemInHand(InteractionHand.MAIN_HAND, bow);
		bow.releaseUsing(helper.getLevel(), player, bow.getUseDuration(player) - heldTicks);
		return TestUtil.projectilesAround(helper, player, 4).stream().filter(arrow -> !before.contains(arrow)).toList();
	}

	@GameTest
	public void perfectShotRequiresTimedRelease(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 1.5, 1, 1.5, 0.0F);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ARROW, 64));
		int window = ReArm.CONFIG.bow.perfectShotTimeframe.get();
		List<AbstractArrow> perfect = release(helper, player, new ItemStack(Items.BOW), 20 + window);
		List<AbstractArrow> late = release(helper, player, new ItemStack(Items.BOW), 21 + window);
		List<AbstractArrow> early = release(helper, player, new ItemStack(Items.BOW), 19);
		helper.assertTrue(perfect.size() == 1 && perfect.getFirst().isCritArrow(), "Releasing inside the perfect shot window should fire a perfect shot");
		helper.assertTrue(late.size() == 1 && !late.getFirst().isCritArrow(), "Releasing after the perfect shot window shouldn't fire a perfect shot");
		helper.assertTrue(early.size() == 1 && !early.getFirst().isCritArrow(), "Releasing before full charge shouldn't fire a perfect shot");
		perfect.forEach(AbstractArrow::discard);
		late.forEach(AbstractArrow::discard);
		early.forEach(AbstractArrow::discard);
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void perfectShotDealsBonusDamage(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob normalTarget = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(1.5, 1, 6.0));
		Mob perfectTarget = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(5.5, 1, 6.0));
		AbstractArrow normal = TestUtil.arrow(helper, new Vec3(1.5, 2.0, 1.5), new ItemStack(Items.BOW));
		AbstractArrow perfect = TestUtil.arrow(helper, new Vec3(5.5, 2.0, 1.5), new ItemStack(Items.BOW));
		perfect.setCritArrow(true);
		normal.shoot(0, 0, 1, 3.0F, 0.0F);
		perfect.shoot(0, 0, 1, 3.0F, 0.0F);
		helper.getLevel().addFreshEntity(normal);
		helper.getLevel().addFreshEntity(perfect);
		float bonus = ReArm.CONFIG.bow.perfectShotAdditionalDamage.get();
		helper.succeedWhen(() -> {
			float normalDamage = normalTarget.getMaxHealth() - normalTarget.getHealth();
			float perfectDamage = perfectTarget.getMaxHealth() - perfectTarget.getHealth();
			helper.assertTrue(normalDamage > 0 && perfectDamage > 0, "Both arrows should hit");
			TestUtil.assertClose(helper, perfectDamage - normalDamage, bonus, "Perfect shot bonus damage");
		});
	}

	@GameTest
	public void multishotFiresMoreArrows(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 1.5, 1, 1.5, 0.0F);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.ARROW, 64));
		int level = ReArm.CONFIG.bow.maxMultishotLevel.get();
		ItemStack bow = TestUtil.enchanted(helper, Items.BOW, Enchantments.MULTISHOT, level);
		List<AbstractArrow> arrows = release(helper, player, bow, 20);
		int expected = 3 + (level - 1) * ReArm.CONFIG.bow.additionalArrowsPerLevel.get();
		helper.assertTrue(arrows.size() == expected, "Multishot " + level + " should fire " + expected + " arrows, fired " + arrows.size());
		for (AbstractArrow arrow : arrows) {
			DamageSource source = helper.getLevel().damageSources().arrow(arrow, player);
			helper.assertTrue(source.is(ReArmDamageTypes.MULTISHOT_ARROW), "Multishot arrows should use the multishot arrow damage type");
			helper.assertTrue(source.is(DamageTypeTags.BYPASSES_COOLDOWN), "Multishot arrows should bypass the invulnerability cooldown");
		}
		arrows.forEach(AbstractArrow::discard);
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void quickstepIsGrantedOnArrowHit(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(2.5, 1, 5.5));
		ItemStack bow = TestUtil.enchanted(helper, Items.BOW, ReArmEnchantments.QUICKSTEP, 1);
		AbstractArrow arrow = TestUtil.arrow(helper, player, bow);
		arrow.shoot(0, 0, 1, 2.0F, 0.0F);
		helper.getLevel().addFreshEntity(arrow);
		helper.succeedWhen(() -> {
			helper.assertTrue(player.hasEffect(ReArmEffects.BACKSTEP_EFFECT), "Hitting with a Quickstep bow should grant the Quickstep effect");
			TestUtil.removePlayer(helper, player);
		});
	}
}
