package me.pajic.rearm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

//~ if <26.2 'EntityTypes' -> 'EntityType'
import static net.minecraft.world.entity.EntityTypes.*;

public class TridentTests {

	@GameTest(maxTicks = 40)
	public void impalingAffectsWetMobs(GameTestHelper helper) {
		TestUtil.floor(helper);
		helper.setBlock(new BlockPos(5, 1, 2), Blocks.WATER);
		Mob dry = helper.spawnWithNoFreeWill(PIG, new Vec3(1.5, 1, 2.5));
		Mob wet = helper.spawnWithNoFreeWill(PIG, new Vec3(5.5, 1, 2.5));
		ItemStack trident = TestUtil.enchanted(helper, Items.TRIDENT, Enchantments.IMPALING, 5);
		helper.succeedWhen(() -> {
			var source = helper.getLevel().damageSources().generic();
			float dryDamage = EnchantmentHelper.modifyDamage(helper.getLevel(), trident, dry, source, 8.0F);
			float wetDamage = EnchantmentHelper.modifyDamage(helper.getLevel(), trident, wet, source, 8.0F);
			TestUtil.assertClose(helper, dryDamage, 8.0F, "Impaling damage against a dry pig");
			helper.assertTrue(wetDamage > 8.0F, "Impaling should deal extra damage to a pig in water");
		});
	}

	@GameTest
	public void loyalTridentsReturnToTheThrowingHand(GameTestHelper helper) {
		TestUtil.floor(helper);
		ServerPlayer player = TestUtil.player(helper, 2.5, 1, 2.5, 0.0F);
		ItemStack trident = TestUtil.enchanted(helper, Items.TRIDENT, Enchantments.LOYALTY, 3);
		player.setItemInHand(InteractionHand.OFF_HAND, trident.copy());
		player.startUsingItem(InteractionHand.OFF_HAND);
		AbstractArrow thrown = TestUtil.trident(helper, player, trident);
		player.stopUsingItem();
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		thrown.setNoPhysics(true);
		helper.getLevel().addFreshEntity(thrown);
		thrown.playerTouch(player);
		helper.assertTrue(player.getOffhandItem().is(Items.TRIDENT), "The trident should return to the off hand it was thrown from");
		helper.assertTrue(player.getMainHandItem().isEmpty(), "The trident shouldn't end up in the main hand");
		TestUtil.removePlayer(helper, player);
		helper.succeed();
	}

	@GameTest
	public void tridentsReturnFromTheVoid(GameTestHelper helper) {
		AbstractArrow trident = TestUtil.trident(helper, new Vec3(2.5, 2, 2.5), TestUtil.enchanted(helper, Items.TRIDENT, Enchantments.LOYALTY, 1));
		trident.setPos(trident.getX(), -70, trident.getZ());
		trident.setNoGravity(true);
		helper.getLevel().addFreshEntity(trident);
		helper.succeedWhen(() -> {
			helper.assertTrue(trident.isNoPhysics(), "Tridents below the world should start returning");
			trident.discard();
		});
	}
}
