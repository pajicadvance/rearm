package me.pajic.rearm.gametest.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;

//? >=26.1
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerImplInvoker {
	//? >=26.1 {
	@Invoker("markClientLoaded")
	void rearm$markClientLoaded();
	//?}
}
