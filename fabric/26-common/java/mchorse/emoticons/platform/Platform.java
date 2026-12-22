package mchorse.emoticons.platform;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;
import net.minecraft.resources.Identifier;

public final class Platform {
	public static final Identifier UPDATE_CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "emote");

	public static Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	public static void send(ServerPlayer player, EmoteNetwork.Update update) {
		ServerPlayNetworking.send(player, update);
	}
}
