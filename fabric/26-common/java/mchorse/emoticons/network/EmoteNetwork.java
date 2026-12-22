package mchorse.emoticons.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class EmoteNetwork {
	public static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "emote");
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(Request.ID, Request.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Update.ID, Update.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Request.ID, (payload, context) -> {
			ServerPlayer player = context.player();
			MinecraftServer server = context.server();
			String key = payload.key();
			server.execute(() -> {
			if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.onGround())) {
				send(player, player.getUUID(), "", 0);
				return;
			}
			if (key.isEmpty()) ACTIVE.remove(player.getUUID());
			else ACTIVE.put(player.getUUID(), new State(player, key));
			broadcast(server, player.getUUID(), key, 0);
			});
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.player;
			for (Map.Entry<UUID, State> entry : ACTIVE.entrySet()) {
				State state = entry.getValue();
				send(player, entry.getKey(), state.key, state.age);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayer player = handler.player;
			if (ACTIVE.remove(player.getUUID()) != null) broadcast(server, player.getUUID(), "", 0);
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
	private static void send(ServerPlayer player, UUID id, String key, int age) {
		ServerPlayNetworking.send(player, new Update(id, key, age));
	}
	private static void broadcast(MinecraftServer server, UUID id, String key, int age) {
		for (ServerPlayer player : PlayerLookup.all(server)) send(player, id, key, age);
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
		public static final Type<Update> ID = new Type<>(CHANNEL);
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
