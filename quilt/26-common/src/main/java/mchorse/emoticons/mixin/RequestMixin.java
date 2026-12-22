package mchorse.emoticons.mixin;

import java.util.ArrayList;
import java.util.List;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerboundCustomPayloadPacket.class)
public abstract class RequestMixin {
    @ModifyArg(method = "<clinit>", index = 1, at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;codec(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$FallbackProvider;Ljava/util/List;)Lnet/minecraft/network/codec/StreamCodec;"))
    private static <B extends FriendlyByteBuf> List<CustomPacketPayload.TypeAndCodec<? super B, ?>> emoticons$register(List<CustomPacketPayload.TypeAndCodec<? super B, ?>> codecs) {
        var result = new ArrayList<>(codecs);
        result.add(new CustomPacketPayload.TypeAndCodec<>(EmoteNetwork.Request.ID, EmoteNetwork.Request.CODEC));
        return result;
    }
}
