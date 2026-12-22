package mchorse.emoticons.client;

import mchorse.emoticons.ClientConfig;
import mchorse.emoticons.common.emotes.Emote;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;

public final class EmoteSound extends AbstractTickableSoundInstance {
	private final LivingEntity player;
	private EmoteSound(LivingEntity player, Emote emote) {
		super(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("emoticons", emote.key)), SoundSource.PLAYERS, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom());
		this.player = player;
		looping = emote.looping;
		pitch = Math.max(0, Math.min(1, ClientConfig.instance.volume));
		tick();
	}
	public static EmoteSound play(LivingEntity player, Emote emote) {
		if (!ClientConfig.instance.sounds) return null;
		Minecraft mc = Minecraft.getInstance();
		if (mc.getSoundManager().getSoundEvent(Identifier.fromNamespaceAndPath("emoticons", emote.key)) == null) return null;
		EmoteSound sound = new EmoteSound(player, emote);
		mc.getSoundManager().play(sound);
		return sound;
	}
	public void tick() {
		x = (float) player.getX(); y = (float) player.getY(); z = (float) player.getZ();
		if (!player.isAlive()) finish();
	}
	public void finish() {
		stop();
		Minecraft.getInstance().getSoundManager().stop(this);
	}
}
