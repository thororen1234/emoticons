package mchorse.emoticons.network.client;

import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.common.emotes.Emotes;
import mchorse.emoticons.network.common.PacketEmote;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ClientHandlerEmote implements IMessageHandler<PacketEmote, IMessage>
{
    @Override
    @SideOnly(Side.CLIENT)
    public IMessage onMessage(final PacketEmote message, MessageContext ctx)
    {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().theWorld == null) return;
            Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(message.id);
            if (entity instanceof EntityPlayer)
            {
                EmoteController.get((EntityPlayer) entity).setEmote(Emotes.get(message.key), (EntityPlayer) entity);
            }
        });
        return null;
    }
}
