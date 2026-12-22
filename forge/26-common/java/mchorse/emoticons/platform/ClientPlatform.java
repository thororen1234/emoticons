package mchorse.emoticons.platform;

import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.network.ClientEmoteNetwork;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.network.PacketDistributor;

public final class ClientPlatform {
	static void init() {
		RegisterKeyMappingsEvent.BUS.addListener(event -> KeyboardHandler.init(event::register));
	}

	public static void send(EmoteNetwork.Request request) {
		var connection = Minecraft.getInstance().getConnection();
		if (connection != null && Platform.CHANNEL.isRemotePresent(connection.getConnection())) {
			Platform.CHANNEL.send(request, PacketDistributor.SERVER.noArg());
		}
	}

	static void receive(EmoteNetwork.Update packet) {
		ClientEmoteNetwork.receive(packet);
	}
}
