import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Packet250CustomPayload;
import net.minecraft.src.WorldServer;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class mod_Emoticons extends BaseMod {
    public String getVersion() {
        return "0.1.0";
    }

    public void load() {
        ModLoader.registerPacketChannel(this, "emoticons");
    }

    public void onPacket250Received(EntityPlayer player, Packet250CustomPayload packet) {
        if (packet.data == null || packet.data.length > 64) return;
        String key = new String(packet.data, StandardCharsets.US_ASCII);
        if (!key.matches("[a-z0-9_]+(:[a-z0-9_]+)?")) return;
        Packet250CustomPayload response = new Packet250CustomPayload();
        response.channel = "emoticons";
        response.length = packet.data.length + 4;
        response.data = ByteBuffer.allocate(response.length).putInt(player.entityId).put(packet.data).array();
        ((WorldServer) player.worldObj).entityTracker.sendPacketToTrackedPlayers(player, response);
    }
}
