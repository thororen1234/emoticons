package mchorse.emoticons.network;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public final class EmoteNetwork {
	public static final Identifier CHANNEL = Identifier.of("emoticons", "emote");
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	public static void receive(MinecraftServer server, ServerPlayerEntity player, String key) {
		server.execute(() -> {
			if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.isOnGround())) {
				send(player, player.getUuid(), "", 0);
				return;
			}
			if (key.isEmpty()) ACTIVE.remove(player.getUuid());
			else ACTIVE.put(player.getUuid(), new State(player, key));
			broadcast(server, player.getUuid(), key, 0);
		});
	}

	public static void join(ServerPlayerEntity player) {
		for (Map.Entry<UUID, State> entry : ACTIVE.entrySet()) {
			State state = entry.getValue();
			send(player, entry.getKey(), state.key, state.age);
		}
	}

	public static void leave(MinecraftServer server, ServerPlayerEntity player) {
		if (ACTIVE.remove(player.getUuid()) != null) broadcast(server, player.getUuid(), "", 0);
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

	private static void send(ServerPlayerEntity player, UUID id, String key, int age) {
		player.networkHandler.sendPacket(new CustomPayloadS2CPacket(new Update(id, key, age)));
	}
	private static void broadcast(MinecraftServer server, UUID id, String key, int age) {
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) send(player, id, key, age);
	}
	public record Request(String key) implements CustomPayload {
		public static final Id<Request> ID = new Id<>(CHANNEL);
		public static final PacketCodec<PacketByteBuf, Request> CODEC = PacketCodec.of(
				(payload, buffer) -> buffer.writeString(payload.key, 128),
				buffer -> new Request(buffer.readString(128)));

		@Override
		public Id<Request> getId() {
			return ID;
		}
	}
	public record Update(UUID id, String key, int age) implements CustomPayload {
		public static final Id<Update> ID = new Id<>(CHANNEL);
		public static final PacketCodec<PacketByteBuf, Update> CODEC = PacketCodec.of(
				(payload, buffer) -> { buffer.writeUuid(payload.id); buffer.writeString(payload.key, 128); buffer.writeInt(payload.age); },
				buffer -> new Update(buffer.readUuid(), buffer.readString(128), buffer.readInt()));

		@Override
		public Id<Update> getId() {
			return ID;
		}
	}
	private static final class State {
		final ServerPlayerEntity player;
		final String key;
		final int duration;
		final boolean looping;
		final double x, y, z;
		final Object world;
		int age;
		State(ServerPlayerEntity player, String key) {
			this.player = player; this.key = key;
			int[] definition = EmoteCatalog.get(key);
			duration = definition[0]; looping = definition[1] != 0;
			x = player.getX(); y = player.getY(); z = player.getZ(); world = player.getEntityWorld();
		}
		boolean expired() {
			double dx = player.getX() - x, dy = player.getY() - y, dz = player.getZ() - z;
			return !player.isAlive() || player.getEntityWorld() != world || player.isSleeping()
					|| dx * dx + dy * dy + dz * dz > 0.01 || (!looping && age >= duration);
		}
	}
}
