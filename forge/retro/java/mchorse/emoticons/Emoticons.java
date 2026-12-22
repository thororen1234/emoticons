package mchorse.emoticons;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.network.IPacketHandler;
import cpw.mods.fml.common.network.NetworkMod;
import cpw.mods.fml.common.network.Player;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetworkManager;
import net.minecraft.network.packet.Packet250CustomPayload;
import net.minecraft.world.WorldServer;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

@Mod(modid = "emoticons", name = "Emoticons", version = "@VERSION@")
@NetworkMod(clientSideRequired = false, serverSideRequired = false, channels = "emoticons", packetHandler = Emoticons.class)
public class Emoticons implements IPacketHandler {
    public static java.util.List<String> keys(net.minecraft.nbt.NBTTagCompound tag) {
        java.util.List<String> keys = new java.util.ArrayList<>();
        for (Object entry : tag.getTags()) keys.add(((net.minecraft.nbt.NBTBase) entry).getName());
        return keys;
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (FMLCommonHandler.instance().getSide().isClient()) new ClientProxy().init();
    }

    public void onPacketData(INetworkManager manager, Packet250CustomPayload packet, Player sender) {
        if (!(sender instanceof EntityPlayer) || packet.data == null || packet.data.length > 68) return;
        EntityPlayer player = (EntityPlayer) sender;
        if (player.worldObj instanceof WorldServer) {
            String key = new String(packet.data, StandardCharsets.US_ASCII);
            if (!key.matches("[a-z0-9_]+(:[a-z0-9_]+)?") || packet.data.length > 64) return;
            byte[] data = ByteBuffer.allocate(4 + packet.data.length).putInt(player.entityId).put(packet.data).array();
            ((WorldServer) player.worldObj).getEntityTracker().sendPacketToAllPlayersTrackingEntity(player, new Packet250CustomPayload("emoticons", data));
        } else if (packet.data.length > 4) {
            mchorse.emoticons.client.ClientTicks.receive(ByteBuffer.wrap(packet.data).getInt(), new String(packet.data, 4, packet.data.length - 4, StandardCharsets.US_ASCII));
        }
    }
}
