package mchorse.emoticons.mixin;

import java.util.ArrayList;
import java.util.List;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CustomPayloadS2CPacket.class)
public abstract class UpdateMixin {
	@ModifyArg(method = "<clinit>", index = 1, at = @At(value = "INVOKE", ordinal = 0,
		target = "Lnet/minecraft/network/packet/CustomPayload;createCodec(Lnet/minecraft/network/packet/CustomPayload$CodecFactory;Ljava/util/List;)Lnet/minecraft/network/codec/PacketCodec;"))
	private static <B extends PacketByteBuf> List<CustomPayload.Type<? super B, ?>> emoticons$register(List<CustomPayload.Type<? super B, ?>> codecs) {
		var result = new ArrayList<>(codecs);
		result.add(new CustomPayload.Type<>(EmoteNetwork.Update.ID, EmoteNetwork.Update.CODEC));
		return result;
	}
}
