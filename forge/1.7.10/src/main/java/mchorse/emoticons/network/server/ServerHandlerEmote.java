package mchorse.emoticons.network.server;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mchorse.emoticons.network.Dispatcher;
import mchorse.emoticons.network.common.PacketEmote;
import net.minecraft.entity.player.EntityPlayerMP;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public class ServerHandlerEmote implements IMessageHandler<PacketEmote, IMessage>
{
    private final Map<EntityPlayerMP, PacketEmote> pending = new ConcurrentHashMap<>();

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END) return;
        for (EntityPlayerMP player : pending.keySet())
        {
            PacketEmote message = pending.remove(player);
            if (message != null && player.isEntityAlive() && player.worldObj.playerEntities.contains(player))
            {
                message.id = player.getEntityId();
                Dispatcher.sendToTracked(player, message);
            }
        }
    }

    @Override
    public IMessage onMessage(final PacketEmote message, MessageContext ctx)
    {
        if (message.key.length() > 128 || !message.key.matches("(?:[a-zA-Z0-9_.-]+(?::[a-zA-Z0-9_.-]+)?)?")) return null;
        final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        pending.put(player, message);
        return null;
    }
}
