package mchorse.emoticons.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import mchorse.emoticons.client.KeyboardHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Shadow @Final @Mutable public KeyMapping[] keyMappings;

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
    private void emoticons$keys(CallbackInfo ci) {
        var keys = new ArrayList<>(Arrays.asList(keyMappings));
        KeyboardHandler.init(keys::add);
        keyMappings = keys.toArray(KeyMapping[]::new);
    }
}
