package mchorse.emoticons.mixin;

import mchorse.emoticons.ClientProxy;
import mchorse.emoticons.ClientState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Unique private boolean emoticons$initialized;

    @Inject(method = "tick", at = @At("TAIL"))
    private void emoticons$tick(CallbackInfo ci) {
        if (!emoticons$initialized) {
            new ClientProxy().init();
            emoticons$initialized = true;
        }
        ClientState.tick((Minecraft) (Object) this);
    }
}
