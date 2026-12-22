package mchorse.emoticons;

import net.fabricmc.api.ModInitializer;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.EmoteCatalog;

public class MainEntrypoint implements ModInitializer {
	public void onInitialize() {
		EmoteCatalog.loadCustom();
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.serverboundPlay().register(EmoteNetwork.Request.ID, EmoteNetwork.Request.CODEC);
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(EmoteNetwork.Update.ID, EmoteNetwork.Update.CODEC);
		net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(EmoteNetwork.Request.ID,
				(payload, context) -> EmoteNetwork.receive(context.player(), payload));
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> EmoteNetwork.join(handler.player));
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> EmoteNetwork.leave(server, handler.player));
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> EmoteNetwork.clear());
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(EmoteNetwork::tick);
	}
}
