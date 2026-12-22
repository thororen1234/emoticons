package mchorse.emoticons.network;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import java.util.*;

public final class EmoteNetwork {
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	public static void receive(ServerPlayerEntity player, String key) {
		if (!key.isEmpty() && (!EmoteCatalog.valid(key) || !player.isAlive() || !player.@ground@)) {
			Transport.update(player, player.getUuid(), "", 0);
			return;
		}
		if (key.isEmpty()) ACTIVE.remove(player.getUuid());
		else ACTIVE.put(player.getUuid(), new State(player, key));
		broadcast(player.getServer(), player.getUuid(), key);
	}

	public static void join(ServerPlayerEntity player) {
		for (Map.Entry<UUID, State> entry : ACTIVE.entrySet()) {
			State state = entry.getValue();
			Transport.update(player, entry.getKey(), state.key, state.age);
		}
	}

	public static void leave(ServerPlayerEntity player) {
		if (ACTIVE.remove(player.getUuid()) != null) broadcast(player.getServer(), player.getUuid(), "");
	}

	public static void clear() {
		ACTIVE.clear();
	}

	public static void tick() {
		Iterator<Map.Entry<UUID, State>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, State> entry = iterator.next();
			State state = entry.getValue();
			if (state.expired()) {
				iterator.remove();
				broadcast(state.player.getServer(), entry.getKey(), "");
			} else state.age++;
		}
	}

	private static void broadcast(MinecraftServer server, UUID id, String key) {
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) Transport.update(player, id, key, 0);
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
