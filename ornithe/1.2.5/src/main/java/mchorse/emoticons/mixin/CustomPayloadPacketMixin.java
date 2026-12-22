package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.packet.CustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.DataOutputStream;

@Mixin(CustomPayloadPacket.class)
public abstract class CustomPayloadPacketMixin {
    @Shadow public String channel;
    @Shadow public int size;
    @Shadow public byte[] data;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void emoticons$receive(PacketHandler handler, CallbackInfo ci) {
        if ("emoticons:emote".equals(channel) && handler instanceof EmoteNetwork) {
            ((EmoteNetwork) handler).emoticons$receive(data == null ? new byte[0] : data);
            ci.cancel();
        }
    }

    @Inject(method = "write", at = @At("HEAD"))
    private void emoticons$setPayloadSize(DataOutputStream output, CallbackInfo ci) {
        if (size == 0 && data != null) size = data.length;
    }
}
