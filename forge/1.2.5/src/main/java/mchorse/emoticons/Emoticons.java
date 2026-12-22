package mchorse.emoticons;

import net.minecraft.src.NBTBase;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.Packet250CustomPayload;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Emoticons {
    public static List<String> keys(NBTTagCompound tag) {
        List<String> keys = new ArrayList<>();
        for (Object entry : tag.getTags()) keys.add(((NBTBase) entry).getName());
        return keys;
    }

    public static void send(String key) {
        if (!ClientProxy.minecraft.isMultiplayerWorld()) return;
        Packet250CustomPayload packet = new Packet250CustomPayload();
        packet.channel = "emoticons";
        packet.data = key.getBytes(StandardCharsets.US_ASCII);
        packet.length = packet.data.length;
        ClientProxy.minecraft.getSendQueue().addToSendQueue(packet);
    }

    public static double wrap(double angle) {
        angle %= 360;
        if (angle >= 180) angle -= 360;
        if (angle < -180) angle += 360;
        return angle;
    }

    public static float wrap(float angle) {
        return (float) wrap((double) angle);
    }
}
