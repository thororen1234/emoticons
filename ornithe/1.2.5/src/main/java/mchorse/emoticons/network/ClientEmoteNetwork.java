package mchorse.emoticons.network;

import mchorse.emoticons.ClientEntrypoint;

import java.nio.charset.StandardCharsets;

public class ClientEmoteNetwork {
    public static void send(String key) {
        if (ClientEntrypoint.minecraft.getNetworkHandler() != null) {
            ClientEntrypoint.minecraft.getNetworkHandler().sendPacket(EmoteNetwork.packet(key.getBytes(StandardCharsets.UTF_8)));
        }
    }
}
