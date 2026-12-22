package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerListenerMixin {
	@Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
	private void emoticons$receive(CustomPayloadC2SPacket packet, CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayNetworkHandler handler && packet.payload() instanceof EmoteNetwork.Request request) {
			ServerPlayerEntity player = handler.player;
			EmoteNetwork.receive(player.getServer(), player, request.key());
			ci.cancel();
		}
	}
}
