package mchorse.emoticons.platform;

import mchorse.emoticons.network.EmoteNetwork;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import java.nio.file.Path;

public final class Platform {
    public static final Identifier UPDATE_CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "emote");

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static void send(ServerPlayer player, EmoteNetwork.Update update) {
        player.connection.send(new ClientboundCustomPayloadPacket(update));
    }
}
