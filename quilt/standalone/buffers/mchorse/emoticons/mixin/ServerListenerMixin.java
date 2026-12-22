package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerListenerMixin {
	@Shadow public ServerPlayerEntity player;

	@Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
	private void emoticons$receive(CustomPayloadC2SPacket packet, CallbackInfo ci) {
		RequestAccessor payload = (RequestAccessor) (Object) packet;
		if (!EmoteNetwork.CHANNEL.equals(payload.emoticons$channel())) return;
		String key = payload.emoticons$data().readString(128);
		EmoteNetwork.receive(player.getServer(), player, key);
		ci.cancel();
	}
}
