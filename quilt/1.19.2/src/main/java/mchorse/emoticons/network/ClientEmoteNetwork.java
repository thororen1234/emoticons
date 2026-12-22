package mchorse.emoticons.network;

import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.common.emotes.Emote;
import mchorse.emoticons.common.emotes.Emotes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import java.util.*;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

public final class ClientEmoteNetwork {
	private static final Map<UUID, Pending> STATES = new HashMap<>();
	public static void clear() {
		STATES.clear();
	}

	public static void receive(UUID id, String key, int elapsed) {
		MinecraftClient client = MinecraftClient.getInstance();
		int age = Math.max(0, elapsed);
		client.execute(() -> {
			if (key.isEmpty()) {
				STATES.remove(id);
				EmoteController state = EmoteController.cache.get(id);
				if (state != null && client.world != null) {
					for (Object object : client.world.getPlayers()) {
						PlayerEntity player = (PlayerEntity) object;
						if (id.equals(player.getUuid())) state.setEmote(null, player);
					}
				}
			} else if (Emotes.has(key)) {
				STATES.put(id, new Pending(key, age));
			}
		});
	}

	public static void send(String key) {
		if (MinecraftClient.getInstance().getNetworkHandler() == null) return;
		PacketByteBuf buffer = new PacketByteBuf(io.netty.buffer.Unpooled.buffer());
		buffer.writeString(key, 128);
		MinecraftClient.getInstance().getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(EmoteNetwork.CHANNEL, buffer));
	}

	public static void tick(MinecraftClient client) {
		for (Pending state : STATES.values()) state.age++;
		for (Object object : client.world.getPlayers()) {
			PlayerEntity player = (PlayerEntity) object;
			Pending pending = STATES.get(player.getUuid());
			if (pending == null || pending.applied == player) continue;
			Emote emote = Emotes.get(pending.key);
			if (emote == null || (!emote.looping && pending.age >= emote.duration)) continue;
			EmoteController state = (EmoteController) EmoteController.get(player);
			// The local action already began before the server echo arrived.
			if (player != client.player || state.getEmote() == null || !state.getEmote().getKey().equals(pending.key)) {
				state.setEmote(emote, player);
				state.seek(pending.age);
			}
			pending.applied = player;
		}
	}
	private static final class Pending {
		final String key;
		int age;
		PlayerEntity applied;
		Pending(String key, int age) { this.key = key; this.age = age; }
	}
}
