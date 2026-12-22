package mchorse.emoticons.platform;

import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.network.ClientEmoteNetwork;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;

public final class ClientPlatform {
	static void init(IEventBus bus) {
		bus.addListener(RegisterKeyMappingsEvent.class, event -> KeyboardHandler.init(event::register));
	}

	public static void send(EmoteNetwork.Request request) {
		var connection = Minecraft.getInstance().getConnection();
		if (connection != null && NetworkRegistry.hasChannel((ICommonPacketListener) connection, request.type().id())) {
			ClientPacketDistributor.sendToServer(request);
		}
	}

	static void receive(EmoteNetwork.Update packet) {
		ClientEmoteNetwork.receive(packet);
	}
}
