package mchorse.emoticons;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.network.ClientEmoteNetwork;

public class ClientEntrypoint implements ClientModInitializer {
	private boolean initialized;
	public void onInitializeClient() {
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (!initialized) { new ClientProxy().init(); initialized = true; }
		});
		KeyboardHandler.init(net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper::registerKeyMapping);
		mchorse.emoticons.client.ParticleEvents.init();
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
				mchorse.emoticons.network.EmoteNetwork.Update.ID, (payload, context) -> ClientEmoteNetwork.receive(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.clear());
		ClientTickEvents.END_CLIENT_TICK.register(ClientState::tick);
	}
}
