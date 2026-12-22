package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerNetworkMixin implements EmoteNetwork {
    @Shadow private ServerPlayerEntity player;

    public void emoticons$receive(byte[] bytes) {
        if (bytes.length > 128) return;
        String key = new String(bytes, StandardCharsets.UTF_8);
        if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.onGround)) return;
        CustomPayloadPacket packet = EmoteNetwork.packet(ByteBuffer.allocate(4 + bytes.length).putInt(player.networkId).put(bytes).array());
        for (Object other : player.world.players) {
            if (other != player && other instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity) other).networkHandler.sendPacket(packet);
            }
        }
    }
}
