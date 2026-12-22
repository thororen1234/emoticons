package mchorse.emoticons.client;

import mchorse.emoticons.ClientConfig;
import mchorse.emoticons.common.emotes.Emote;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import paulscode.sound.SoundSystem;

import java.net.URL;

public class EmoteSound {
    private final SoundSystem system;
    private final String source;

    private EmoteSound(SoundSystem system, EntityLivingBase player, Emote emote, URL url) {
        this.system = system;
        this.source = "emoticons_" + player.entityId;
        system.newSource(false, source, url, emote.key + ".ogg", emote.looping,
                (float) player.posX, (float) player.posY, (float) player.posZ, 2, 16);
        system.setVolume(source, Math.min(1, ClientConfig.instance.volume) * Minecraft.getMinecraft().gameSettings.soundVolume);
        system.play(source);
    }

    public static EmoteSound play(EntityLivingBase player, Emote emote) {
        if (!ClientConfig.instance.sounds || ClientConfig.instance.volume <= 0) return null;
        URL url = EmoteSound.class.getResource("/assets/emoticons/sounds/" + emote.key + ".ogg");
        SoundSystem system = Minecraft.getMinecraft().sndManager.sndSystem;
        return url == null || system == null ? null : new EmoteSound(system, player, emote, url);
    }

    public void finish() {
        system.stop(source);
        system.removeSource(source);
    }
}
