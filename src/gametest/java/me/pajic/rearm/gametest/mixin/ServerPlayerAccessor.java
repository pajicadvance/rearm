package me.pajic.rearm.gametest.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

//? <26.1
/*import org.spongepowered.asm.mixin.gen.Accessor;*/

@Mixin(ServerPlayer.class)
public interface ServerPlayerAccessor {
	//? <26.1 {
	/*@Accessor("spawnInvulnerableTime")
	void rearm$setSpawnInvulnerableTime(int ticks);
	*///?}
}
