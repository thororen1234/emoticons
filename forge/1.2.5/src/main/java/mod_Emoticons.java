import mchorse.emoticons.ClientProxy;
import mchorse.emoticons.client.ClientTicks;
import mchorse.emoticons.client.EntityModelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Packet250CustomPayload;
import net.minecraft.src.Render;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class mod_Emoticons extends BaseMod {
    private final EntityModelHandler models = new EntityModelHandler();
    private ClientTicks ticks;

    public String getVersion() {
        return "0.1.0";
    }

    public void load() {
        ClientProxy.minecraft = ModLoader.getMinecraftInstance();
        new ClientProxy().init();
        ticks = new ClientTicks(models);
        ModLoader.setInGameHook(this, true, true);
        ModLoader.registerPacketChannel(this, "emoticons");
    }

    public void addRenderer(Map<Class<? extends Entity>, Render> renderers) {
        renderers.put(EntityPlayer.class, models);
    }

    public boolean onTickInGame(float partial, Minecraft minecraft) {
        ticks.tickEnd();
        return true;
    }

    public void receiveCustomPacket(Packet250CustomPayload packet) {
        if (packet.data == null || packet.data.length <= 4 || packet.data.length > 68) return;
        ClientTicks.receive(ByteBuffer.wrap(packet.data).getInt(), new String(packet.data, 4, packet.data.length - 4, StandardCharsets.US_ASCII));
    }
}
