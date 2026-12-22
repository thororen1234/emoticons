package mchorse.emoticons.mixin;

import mchorse.emoticons.network.ClientEmoteNetwork;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientListenerMixin {
	@Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
	private void emoticons$receive(CustomPayloadS2CPacket packet, CallbackInfo ci) {
		if (!EmoteNetwork.CHANNEL.equals(packet.getChannel())) return;
		PacketByteBuf data = packet.getData();
		ClientEmoteNetwork.receive(data.readUuid(), data.readString(128), data.readInt());
		ci.cancel();
	}
}
