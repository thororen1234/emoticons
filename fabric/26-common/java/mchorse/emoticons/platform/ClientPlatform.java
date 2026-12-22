package mchorse.emoticons.platform;

import mchorse.emoticons.network.EmoteNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientPlatform {
	public static void send(EmoteNetwork.Request request) {
		if (ClientPlayNetworking.canSend(EmoteNetwork.Request.ID)) ClientPlayNetworking.send(request);
	}
}
