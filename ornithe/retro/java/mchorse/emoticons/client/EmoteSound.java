package mchorse.emoticons.client;

import mchorse.emoticons.ClientConfig;
import mchorse.emoticons.common.emotes.Emote;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.living.LivingEntity;
import paulscode.sound.SoundSystem;

import java.net.URL;

public class EmoteSound {
    private final SoundSystem system;
    private final String source;

    private EmoteSound(SoundSystem system, LivingEntity player, Emote emote, URL url) {
        this.system = system;
        this.source = "emoticons_" + player.networkId;
        system.newSource(false, source, url, emote.key + ".ogg", emote.looping,
                (float) player.x, (float) player.y, (float) player.z, 2, 16);
        system.setVolume(source, Math.min(1, ClientConfig.instance.volume) * Minecraft.getInstance().options.soundVolume);
        system.play(source);
    }

    public static EmoteSound play(LivingEntity player, Emote emote) {
        if (!ClientConfig.instance.sounds || ClientConfig.instance.volume <= 0) return null;
        URL url = EmoteSound.class.getResource("/assets/emoticons/sounds/" + emote.key + ".ogg");
        SoundSystem system = ((mchorse.emoticons.mixin.SoundEngineAccessor) Minecraft.getInstance().soundEngine).emoticons$getSystem();
        return url == null || system == null ? null : new EmoteSound(system, player, emote, url);
    }

    public void finish() {
        system.stop(source);
        system.removeSource(source);
    }
}
