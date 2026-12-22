package mchorse.emoticons.platform;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

public final class ClientPlatform {
    public static void send(EmoteNetwork.Request request) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.send(new ServerboundCustomPayloadPacket(request));
    }
}
