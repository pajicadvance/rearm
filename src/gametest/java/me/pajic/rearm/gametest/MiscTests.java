package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.ability.QuickstepAbility;
import me.pajic.rearm.effect.ReArmEffects;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class MiscTests {

	@GameTest
	public void sneakingReducesDetectionRange(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 2.5, 0.0F);
		Mob watcher = helper.spawnWithNoFreeWill(HUSK, new Vec3(2.5, 1, 6.5));
		player.setShiftKeyDown(true);
		double expected = 1 - ReArm.CONFIG.tweaks.detectionRangeReduction.get() / 100.0;
		TestUtil.assertClose(helper, TestUtil.visibility(helper, player, watcher), expected, "Sneaking player visibility");
		player.setShiftKeyDown(false);
		TestUtil.assertClose(helper, TestUtil.visibility(helper, player, watcher), 1.0, "Standing player visibility");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void quickstepDashesAndBoostsStepHeight(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 2.5, 0.0F);
		player.addEffect(new MobEffectInstance(ReArmEffects.BACKSTEP_EFFECT, 100, 0));
		player.setDeltaMovement(0.1, 0, 0);
		QuickstepAbility.handleQuickstep(player);
		helper.assertTrue(!player.hasEffect(ReArmEffects.BACKSTEP_EFFECT), "Quickstep should consume the effect");
		helper.assertTrue(player.getDeltaMovement().x > 1.0, "Quickstep should dash in the movement direction");
		TestUtil.assertClose(helper, player.getAttributeValue(Attributes.STEP_HEIGHT), 1.0, "Step height while quickstepping");
		helper.runAfterDelay(25, () -> {
			helper.assertTrue(player.getAttributeValue(Attributes.STEP_HEIGHT) < 1.0, "Step height boost should expire");
			TestUtil.removePlayer(helper, player);
			helper.succeed();
		});
	}

	@GameTest
	public void quickstepRequiresTheEffect(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 2.5, 0.0F);
		player.setDeltaMovement(0.1, 0, 0);
		QuickstepAbility.handleQuickstep(player);
		TestUtil.assertClose(helper, player.getDeltaMovement().x, 0.1, "Movement without the Quickstep effect");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void dragonBreathUsesItsOwnDamageType(GameTestHelper helper) {
		TestUtil.floor(helper);
		LivingEntity pig = helper.spawnWithNoFreeWill(PIG, new Vec3(2.5, 1, 2.5));
		pig.addEffect(new MobEffectInstance(ReArmEffects.DRAGON_BREATH, 1, 0));
		helper.succeedWhen(() -> {
			DamageSource source = pig.getLastDamageSource();
			helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "Dragon breath should deal damage");
			helper.assertTrue(source != null && source.is(DamageTypes.DRAGON_BREATH), "Dragon breath should use the dragon breath damage type");
		});
	}
}
