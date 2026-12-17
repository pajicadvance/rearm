package me.pajic.rearm.gametest;

import me.pajic.rearm.ReArm;
import me.pajic.rearm.gametest.mixin.LivingEntityAccessor;
//? >=26.1
import me.pajic.rearm.gametest.mixin.ServerGamePacketListenerImplInvoker;
//? <26.1
/*import me.pajic.rearm.gametest.mixin.ServerPlayerAccessor;*/
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

//~ if <26.1 'arrow.Arrow' -> 'Arrow'
import net.minecraft.world.entity.projectile.arrow.Arrow;
//~ if <26.1 'arrow.ThrownTrident' -> 'ThrownTrident'
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

//? >=26.1 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
//?} else {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
*///?}

public final class TestUtil {

	private TestUtil() {
	}

	public static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(x, 0, z, Blocks.STONE);
			}
		}
	}

	public static ServerPlayer player(GameTestHelper helper, double x, double y, double z, float yRot) {
		helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
		ServerPlayer player = survivalPlayer(helper);
		Vec3 pos = helper.absoluteVec(new Vec3(x, y, z));
		player.teleportTo(pos.x, pos.y, pos.z);
		player.setYRot(yRot);
		player.setYHeadRot(yRot);
		player.setYBodyRot(yRot);
		player.setXRot(0.0F);
		player.setOnGround(true);
		return player;
	}

	private static ServerPlayer survivalPlayer(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player"), false);
		ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, player, cookie);
		player.setGameMode(GameType.SURVIVAL);
		//? >=26.1
		((ServerGamePacketListenerImplInvoker) player.connection).rearm$markClientLoaded();
		//? >26.2 {
		player.setInvulnerableTime(0);
		//?} else if >=26.1 {
		/*player.invulnerableTime = 0;
		*///?} else {
		/*((ServerPlayerAccessor) player).rearm$setSpawnInvulnerableTime(0);
		*///?}
		return player;
	}

	public static void removePlayer(GameTestHelper helper, ServerPlayer player) {
		helper.getLevel().getServer().getPlayerList().remove(player);
	}

	public static void fullAttackStrength(Player player) {
		((LivingEntityAccessor) player).rearm$setAttackStrengthTicker(100);
	}

	public static void block(Player player, ItemStack shield) {
		player.setItemInHand(InteractionHand.OFF_HAND, shield);
		player.startUsingItem(InteractionHand.OFF_HAND);
	}

	public static void blockWithoutParry(Player player, ItemStack shield) {
		boolean parry = ReArm.CONFIG.shield.enableParry.get();
		ReArm.CONFIG.shield.enableParry.validateAndSet(false);
		try {
			block(player, shield);
		} finally {
			ReArm.CONFIG.shield.enableParry.validateAndSet(parry);
		}
	}

	public static boolean hurt(GameTestHelper helper, Entity entity, DamageSource source, float amount) {
		//? >=26.1 {
		return entity.hurtServer(helper.getLevel(), source, amount);
		//?} else {
		/*return entity.hurt(source, amount);
		*///?}
	}

	public static boolean doHurtTarget(GameTestHelper helper, Mob mob, Entity target) {
		//? >=26.1 {
		return mob.doHurtTarget(helper.getLevel(), target);
		//?} else {
		/*return mob.doHurtTarget(target);
		*///?}
	}

	public static <T extends Entity> T create(GameTestHelper helper, EntityType<T> type) {
		//? >=26.1 {
		return type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		//?} else {
		/*return type.create(helper.getLevel());
		*///?}
	}

	@SuppressWarnings("unchecked")
	public static <T extends Entity> T reload(GameTestHelper helper, T entity) {
		T copy = (T) create(helper, entity.getType());
		//? >=26.1 {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		entity.saveWithoutId(output);
		copy.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
		//?} else {
		/*copy.load(entity.saveWithoutId(new CompoundTag()));
		*///?}
		return copy;
	}

	public static boolean isOnCooldown(Player player, ItemStack stack) {
		//? >=26.1 {
		return player.getCooldowns().isOnCooldown(stack);
		//?} else {
		/*return player.getCooldowns().isOnCooldown(stack.getItem());
		*///?}
	}

	public static boolean isFireResistant(ItemStack stack) {
		//? >=26.1 {
		return stack.has(DataComponents.DAMAGE_RESISTANT);
		//?} else {
		/*return stack.has(DataComponents.FIRE_RESISTANT);
		*///?}
	}

	public static ItemStack smith(GameTestHelper helper, Identifier recipeId, ItemStack template, ItemStack base, ItemStack addition) {
		SmithingRecipeInput input = new SmithingRecipeInput(template, base, addition);
		//? >=26.1 {
		RecipeHolder<?> holder = helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, recipeId)).orElseThrow();
		//?} else {
		/*RecipeHolder<?> holder = helper.getLevel().getServer().getRecipeManager().byKey(recipeId).orElseThrow();
		*///?}
		SmithingRecipe recipe = (SmithingRecipe) holder.value();
		if (!recipe.matches(input, helper.getLevel())) return ItemStack.EMPTY;
		//? >=26.1 {
		return recipe.assemble(input);
		//?} else {
		/*return recipe.assemble(input, helper.getLevel().registryAccess());
		*///?}
	}

	public static boolean hasRecipe(GameTestHelper helper, Identifier id) {
		//? >=26.1 {
		return helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent();
		//?} else {
		/*return helper.getLevel().getServer().getRecipeManager().byKey(id).isPresent();
		*///?}
	}

	public static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
	}

	public static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> key, int level) {
		ItemStack stack = new ItemStack(item);
		stack.enchant(enchantment(helper, key), level);
		return stack;
	}

	public static AbstractArrow arrow(GameTestHelper helper, Vec3 relativePos, ItemStack weapon) {
		Vec3 pos = helper.absoluteVec(relativePos);
		return new Arrow(helper.getLevel(), pos.x, pos.y, pos.z, new ItemStack(Items.ARROW), weapon);
	}

	public static AbstractArrow arrow(GameTestHelper helper, LivingEntity owner, ItemStack weapon) {
		return new Arrow(helper.getLevel(), owner, new ItemStack(Items.ARROW), weapon);
	}

	public static AbstractArrow trident(GameTestHelper helper, LivingEntity owner, ItemStack stack) {
		return new ThrownTrident(helper.getLevel(), owner, stack);
	}

	public static AbstractArrow trident(GameTestHelper helper, Vec3 relativePos, ItemStack stack) {
		Vec3 pos = helper.absoluteVec(relativePos);
		return new ThrownTrident(helper.getLevel(), pos.x, pos.y, pos.z, stack);
	}

	public static List<AbstractArrow> projectilesAround(GameTestHelper helper, Entity entity, double range) {
		return helper.getLevel().getEntitiesOfClass(AbstractArrow.class, entity.getBoundingBox().inflate(range));
	}

	public static double baseValue(LivingEntity entity, Holder<Attribute> attribute) {
		AttributeInstance instance = entity.getAttribute(attribute);
		return instance == null ? Double.NaN : instance.getBaseValue();
	}

	public static void assertClose(GameTestHelper helper, double actual, double expected, String what) {
		helper.assertTrue(Math.abs(actual - expected) < 1.0E-4, what + ": expected " + expected + " but was " + actual);
	}

	public static void assertCooldownTicks(GameTestHelper helper, Player player, ItemStack stack, int ticks, String what) {
		helper.assertTrue(isOnCooldown(player, stack), what + " should be on cooldown");
		for (int i = 0; i < ticks - 1; i++) player.getCooldowns().tick();
		helper.assertTrue(isOnCooldown(player, stack), what + " cooldown should last " + ticks + " ticks");
		player.getCooldowns().tick();
		player.getCooldowns().tick();
		helper.assertTrue(!isOnCooldown(player, stack), what + " cooldown should end after " + ticks + " ticks");
	}

	public static double visibility(GameTestHelper helper, LivingEntity entity, Entity lookingEntity) {
		//? >26.2 {
		return entity.getVisibilityPercent(helper.getLevel(), lookingEntity);
		//?} else {
		/*return entity.getVisibilityPercent(lookingEntity);
		*///?}
	}
}
