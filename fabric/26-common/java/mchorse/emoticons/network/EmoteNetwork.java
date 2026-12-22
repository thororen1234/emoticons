package mchorse.emoticons.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class EmoteNetwork {
	public static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "emote");
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	public static void receive(ServerPlayer player, Request payload) {
		MinecraftServer server = player.level().getServer();
		String key = payload.key();
		if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.onGround())) {
			send(player, player.getUUID(), "", 0);
			return;
		}
		if (key.isEmpty()) ACTIVE.remove(player.getUUID());
		else ACTIVE.put(player.getUUID(), new State(player, key));
		broadcast(server, player.getUUID(), key, 0);
	}

	public static void join(ServerPlayer player) {
		for (Map.Entry<UUID, State> entry : ACTIVE.entrySet()) {
			State state = entry.getValue();
			send(player, entry.getKey(), state.key, state.age);
		}
	}

	public static void leave(MinecraftServer server, ServerPlayer player) {
		if (ACTIVE.remove(player.getUUID()) != null) broadcast(server, player.getUUID(), "", 0);
	}

	public static void clear() {
		ACTIVE.clear();
	}

	public static void tick(MinecraftServer server) {
		Iterator<Map.Entry<UUID, State>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, State> entry = iterator.next();
			State state = entry.getValue();
			if (state.expired()) {
				iterator.remove();
				broadcast(server, entry.getKey(), "", 0);
			} else state.age++;
		}
	}
	private static void send(ServerPlayer player, UUID id, String key, int age) {
		mchorse.emoticons.platform.Platform.send(player, new Update(id, key, age));
	}
	private static void broadcast(MinecraftServer server, UUID id, String key, int age) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) send(player, id, key, age);
	}
	public record Request(String key) implements CustomPacketPayload {
		public static final Type<Request> ID = new Type<>(CHANNEL);
		public static final StreamCodec<FriendlyByteBuf, Request> CODEC = StreamCodec.ofMember(
				(payload, buffer) -> buffer.writeUtf(payload.key, 128),
				buffer -> new Request(buffer.readUtf(128)));

		@Override
		public Type<Request> type() {
			return ID;
		}
	}
	public record Update(UUID id, String key, int age) implements CustomPacketPayload {
		public static final Type<Update> ID = new Type<>(mchorse.emoticons.platform.Platform.UPDATE_CHANNEL);
		public static final StreamCodec<FriendlyByteBuf, Update> CODEC = StreamCodec.ofMember(
				(payload, buffer) -> { buffer.writeUUID(payload.id); buffer.writeUtf(payload.key, 128); buffer.writeInt(payload.age); },
				buffer -> new Update(buffer.readUUID(), buffer.readUtf(128), buffer.readInt()));

		@Override
		public Type<Update> type() {
			return ID;
		}
	}
	private static final class State {
		final ServerPlayer player;
		final String key;
		final int duration;
		final boolean looping;
		final double x, y, z;
		final Object world;
		int age;
		State(ServerPlayer player, String key) {
			this.player = player; this.key = key;
			int[] definition = EmoteCatalog.get(key);
			duration = definition[0]; looping = definition[1] != 0;
			x = player.getX(); y = player.getY(); z = player.getZ(); world = player.level();
		}
		boolean expired() {
			double dx = player.getX() - x, dy = player.getY() - y, dz = player.getZ() - z;
			return !player.isAlive() || player.level() != world || player.isSleeping()
					|| dx * dx + dy * dy + dz * dz > 0.01 || (!looping && age >= duration);
		}
	}
}
