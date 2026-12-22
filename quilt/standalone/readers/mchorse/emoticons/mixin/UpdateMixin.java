package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CustomPayloadS2CPacket.class)
public abstract class UpdateMixin {
	@Inject(method = "readPayload", at = @At("HEAD"), cancellable = true)
	private static void emoticons$read(Identifier id, PacketByteBuf buffer, CallbackInfoReturnable<CustomPayload> cir) {
		if (EmoteNetwork.CHANNEL.equals(id)) cir.setReturnValue(new EmoteNetwork.Update(buffer.readUuid(), buffer.readString(128), buffer.readInt()));
	}
}
