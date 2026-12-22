package mchorse.emoticons;

import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.network.ClientEmoteNetwork;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import java.util.*;
import java.util.function.Consumer;

public final class ClientEvents {
	private static boolean initialized;
	private static boolean connected;
	private static Consumer<MinecraftClient> keyboard;
	private static Consumer<KeyBinding> keys;

	public static void init(Consumer<KeyBinding> register) {
		keys = register;
		KeyboardHandler.init();
		keys = null;
	}

	public static KeyBinding registerKeyBinding(KeyBinding key) {
		keys.accept(key);
		return key;
	}

	public static void onTick(Consumer<MinecraftClient> listener) {
		keyboard = listener;
	}

	public static void tick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!initialized) {
			new ClientProxy().init();
			initialized = true;
		}
		if (client.world == null) {
			if (connected) {
				EmoteController.clear();
				ClientEmoteNetwork.clear();
			}
			connected = false;
			return;
		}
		connected = true;
		if (client.isPaused()) return;
		if (keyboard != null) keyboard.accept(client);
		ClientEmoteNetwork.tick(client);
		Set<UUID> present = new HashSet<>();
		for (PlayerEntity player : client.world.getPlayers()) {
			present.add(player.getUuid());
			EmoteController.postUpdate(player);
		}
		EmoteController.retain(present);
	}
}
