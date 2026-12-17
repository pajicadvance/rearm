package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.CripplingThrowAbility;
import me.pajic.rearm.effect.ReArmEffects;
import me.pajic.rearm.enchantment.ReArmEnchantments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;

//~ if <26.1 'ItemUseAnimation' -> 'UseAnim'
import net.minecraft.world.item.ItemUseAnimation;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class AxeTests {

	@GameTest
	public void axesCanBeChargedLikeTridents(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity stand = helper.spawn(ARMOR_STAND, new Vec3(2.5, 1, 2.5));
		ItemStack axe = new ItemStack(Items.IRON_AXE);
		helper.assertTrue(axe.getUseDuration(stand) == 72000, "Axes should be chargeable");
		//~ if <26.1 'ItemUseAnimation.TRIDENT' -> 'UseAnim.SPEAR'
		helper.assertTrue(axe.getUseAnimation() == ItemUseAnimation.TRIDENT, "Axes should use the trident charging animation");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void cripplingThrowSlowsTheTarget(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 1.5, 0.0F);
		Mob target = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(2.5, 1, 5.5));
		ItemStack axe = TestUtil.enchanted(helper, Items.IRON_AXE, ReArmEnchantments.CRIPPLING_THROW, 1);
		player.setItemInHand(InteractionHand.MAIN_HAND, axe);
		axe.releaseUsing(helper.getLevel(), player, axe.getUseDuration(player) - 15);
		helper.assertTrue(player.getMainHandItem().isEmpty(), "The thrown axe should leave the player's hand");
		List<? extends Entity> thrown = helper.getLevel().getEntities(CripplingThrowAbility.AXE, player.getBoundingBox().inflate(4), e -> true);
		helper.assertTrue(thrown.size() == 1, "Releasing a charged axe should throw it");
		helper.succeedWhen(() -> {
			//~ if <26.1 'SLOWNESS' -> 'MOVEMENT_SLOWDOWN'
			helper.assertTrue(target.hasEffect(MobEffects.SLOWNESS), "The axe should stick in the target and slow it");
			helper.assertTrue(target.getHealth() < target.getMaxHealth(), "The axe should damage the target");
			thrown.forEach(Entity::discard);
			TestUtil.removePlayer(helper, player);
		});
	}

	@GameTest(maxTicks = 60)
	public void bleedingDealsDamageOverTime(GameTestHelper helper) {
		TestUtil.floor(helper);
		Mob target = helper.spawnWithNoFreeWill(IRON_GOLEM, new Vec3(2.5, 1, 2.5));
		target.addEffect(new MobEffectInstance(ReArmEffects.BLEEDING, 100, 0));
		float expected = ReArm.CONFIG.axe.cripplingThrowBaseBleedingDPS.get();
		helper.succeedWhen(() -> TestUtil.assertClose(helper, target.getMaxHealth() - target.getHealth(), expected, "Bleeding damage after one second"));
	}
}
