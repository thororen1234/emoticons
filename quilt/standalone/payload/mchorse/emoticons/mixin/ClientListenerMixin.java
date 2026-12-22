package mchorse.emoticons.mixin;

import mchorse.emoticons.network.ClientEmoteNetwork;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.CustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientListenerMixin {
	@Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
	private void emoticons$receive(CustomPayload payload, CallbackInfo ci) {
		if (payload instanceof EmoteNetwork.Update update) {
			ClientEmoteNetwork.receive(update.id(), update.key(), update.age());
			ci.cancel();
		}
	}
}
