package mchorse.emoticons.mixin;

import mchorse.emoticons.ClientEntrypoint;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.common.emotes.Emotes;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.entity.mob.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

@Mixin(ClientNetworkHandler.class)
public abstract class ClientNetworkMixin implements EmoteNetwork {
    public void emoticons$receive(byte[] bytes) {
        if (bytes.length < 4 || bytes.length > 132 || ClientEntrypoint.minecraft.world == null) return;
        int id = ByteBuffer.wrap(bytes).getInt();
        String key = new String(bytes, 4, bytes.length - 4, StandardCharsets.UTF_8);
        if (!key.isEmpty() && !Emotes.has(key)) return;
        for (Object object : ClientEntrypoint.minecraft.world.players) {
            PlayerEntity player = (PlayerEntity) object;
            if (player.networkId == id) {
                EmoteController.get(player).setEmote(key.isEmpty() ? null : Emotes.get(key), player);
                return;
            }
        }
    }
}
