package mchorse.emoticons.client;

import mchorse.emoticons.ClientConfig;
import mchorse.emoticons.common.emotes.Emote;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class EmoteSound extends MovingSoundInstance {
	private final LivingEntity player;
	private EmoteSound(LivingEntity player, Emote emote) {
		super(new SoundEvent(new Identifier("emoticons", emote.key)), SoundCategory.PLAYERS, net.minecraft.client.sound.SoundInstance.createRandom());
		this.player = player;
		repeat = emote.looping;
		pitch = Math.max(0, Math.min(1, ClientConfig.instance.volume));
		tick();
	}
	public static EmoteSound play(LivingEntity player, Emote emote) {
		if (!ClientConfig.instance.sounds) return null;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.getSoundManager().get(new Identifier("emoticons", emote.key)) == null) return null;
		EmoteSound sound = new EmoteSound(player, emote);
		mc.getSoundManager().play(sound);
		return sound;
	}
	public void tick() {
		x = (float) player.getX(); y = (float) player.getY(); z = (float) player.getZ();
		if (!player.isAlive()) finish();
	}
	public void finish() {
		setDone();
		MinecraftClient.getInstance().getSoundManager().stop(this);
	}
}
