package mchorse.emoticons.mixin;

import net.minecraft.client.sound.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import paulscode.sound.SoundSystem;

@Mixin(SoundEngine.class)
public interface SoundEngineAccessor {
    @Accessor("system")
    SoundSystem emoticons$getSystem();
}
