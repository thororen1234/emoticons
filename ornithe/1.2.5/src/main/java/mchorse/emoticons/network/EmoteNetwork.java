package mchorse.emoticons.network;

import net.minecraft.network.packet.CustomPayloadPacket;

public interface EmoteNetwork {
    void emoticons$receive(byte[] bytes);

    static CustomPayloadPacket packet(byte[] bytes) {
        CustomPayloadPacket packet = new CustomPayloadPacket();
        packet.channel = "emoticons:emote";
        packet.size = bytes.length;
        packet.data = bytes;
        return packet;
    }
}
