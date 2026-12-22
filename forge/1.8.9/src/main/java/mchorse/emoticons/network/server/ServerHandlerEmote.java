package mchorse.emoticons.network.server;

import mchorse.emoticons.network.Dispatcher;
import mchorse.emoticons.network.common.PacketEmote;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ServerHandlerEmote implements IMessageHandler<PacketEmote, IMessage>
{
    @Override
    public IMessage onMessage(final PacketEmote message, MessageContext ctx)
    {
        if (message.key.length() > 128 || !message.key.matches("(?:[a-zA-Z0-9_.-]+(?::[a-zA-Z0-9_.-]+)?)?")) return null;
        final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        ((net.minecraft.world.WorldServer) player.worldObj).addScheduledTask(() -> {
            if (!player.isEntityAlive()) return;
            message.id = player.getEntityId();
            Dispatcher.sendToTracked(player, message);
        });
        return null;
    }
}
