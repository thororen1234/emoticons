package mchorse.emoticons.network.client;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.common.emotes.Emotes;
import mchorse.emoticons.network.common.PacketEmote;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandlerEmote implements IMessageHandler<PacketEmote, IMessage> {
    private static final Map<Integer, String> pending = new ConcurrentHashMap<>();

    public IMessage onMessage(PacketEmote message, MessageContext context) {
        pending.put(message.id, message.key);
        return null;
    }

    public static void update(EntityPlayer player) {
        String key = pending.remove(player.getEntityId());
        if (key != null) EmoteController.get(player).setEmote(Emotes.get(key), player);
    }
}
