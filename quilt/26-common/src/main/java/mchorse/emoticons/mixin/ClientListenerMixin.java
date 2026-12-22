package mchorse.emoticons.mixin;

import mchorse.emoticons.ClientState;
import mchorse.emoticons.network.ClientEmoteNetwork;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientListenerMixin {
    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void emoticons$receive(CustomPacketPayload payload, CallbackInfo ci) {
        if (payload instanceof EmoteNetwork.Update update) {
            ClientEmoteNetwork.receive(update);
            ci.cancel();
        }
    }

    @Inject(method = "clearLevel", at = @At("HEAD"))
    private void emoticons$clear(CallbackInfo ci) {
        ClientState.clear();
    }
}
