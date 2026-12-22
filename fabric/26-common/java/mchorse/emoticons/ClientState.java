package mchorse.emoticons;

import net.minecraft.world.entity.player.Player;
import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.network.ClientEmoteNetwork;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ClientState {
	public static void clear() {
		EmoteController.clear();
		ClientEmoteNetwork.clear();
		mchorse.emoticons.client.particles.ModelParticle.clear();
	}

	public static void tick(net.minecraft.client.Minecraft client) {
		KeyboardHandler.tick(client);
		if (client.level == null || client.isPaused()) return;
		ClientEmoteNetwork.tick(client);
		Set<UUID> present = new HashSet<>();
		for (Object object : client.level.players()) {
			Player player = (Player) object;
			present.add(player.getUUID());
			EmoteController.postUpdate(player);
		}
		EmoteController.retain(present);
	}
}
