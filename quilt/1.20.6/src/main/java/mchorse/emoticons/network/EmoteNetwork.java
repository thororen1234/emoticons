package mchorse.emoticons.network;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/** Version 1 protocol: C2S key; S2C UUID, key and elapsed ticks. */
public final class EmoteNetwork {
	public static final Identifier CHANNEL = new Identifier("emoticons", "emote");
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	public static void init() {
		PayloadTypeRegistry.playC2S().register(Request.ID, Request.CODEC);
		PayloadTypeRegistry.playS2C().register(Update.ID, Update.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Request.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			MinecraftServer server = player.getServer();
			String key = payload.key();
			server.execute(() -> {
			if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.isOnGround())) {
				send(player, player.getUuid(), "", 0);
				return;
			}
			if (key.isEmpty()) ACTIVE.remove(player.getUuid());
			else ACTIVE.put(player.getUuid(), new State(player, key));
			broadcast(server, player.getUuid(), key, 0);
			});
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.player;
			for (Map.Entry<UUID, State> entry : ACTIVE.entrySet()) {
				State state = entry.getValue();
				send(player, entry.getKey(), state.key, state.age);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.player;
			if (ACTIVE.remove(player.getUuid()) != null) broadcast(server, player.getUuid(), "", 0);
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Iterator<Map.Entry<UUID, State>> iterator = ACTIVE.entrySet().iterator();
			while (iterator.hasNext()) {
				Map.Entry<UUID, State> entry = iterator.next();
				State state = entry.getValue();
				if (state.expired()) {
					iterator.remove();
					broadcast(server, entry.getKey(), "", 0);
				} else state.age++;
			}
		});
	}
	private static void send(ServerPlayerEntity player, UUID id, String key, int age) {
		ServerPlayNetworking.send(player, new Update(id, key, age));
	}
	private static void broadcast(MinecraftServer server, UUID id, String key, int age) {
		for (ServerPlayerEntity player : PlayerLookup.all(server)) send(player, id, key, age);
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
			x = player.getX(); y = player.getY(); z = player.getZ(); world = player.getWorld();
		}
		boolean expired() {
			double dx = player.getX() - x, dy = player.getY() - y, dz = player.getZ() - z;
			return !player.isAlive() || player.getWorld() != world || player.isSleeping()
					|| dx * dx + dy * dy + dz * dz > 0.01 || (!looping && age >= duration);
		}
	}
}
