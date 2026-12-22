package mchorse.emoticons.mixin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import mchorse.emoticons.ClientProxy;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.client.KeyboardHandler;
import mchorse.emoticons.network.ClientEmoteNetwork;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	@Unique private boolean emoticons$initialized;
	@Unique private ClientPlayNetworkHandler emoticons$connection;

	@Inject(method = "tick", at = @At("HEAD"))
	private void emoticons$start(CallbackInfo ci) {
		if (!emoticons$initialized) {
			new ClientProxy().init();
			emoticons$initialized = true;
		}
		ClientPlayNetworkHandler connection = MinecraftClient.getInstance().getNetworkHandler();
		if (emoticons$connection != connection) {
			ClientEmoteNetwork.clear();
			EmoteController.clear();
			emoticons$connection = connection;
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void emoticons$tick(CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.isPaused()) return;
		if (client.player != null && client.currentScreen == null) KeyboardHandler.onKeyPress(client.player);
		ClientEmoteNetwork.tick(client);
		Set<UUID> present = new HashSet<>();
		for (Object object : client.world.getPlayers()) {
			PlayerEntity player = (PlayerEntity) object;
			present.add(player.getUuid());
			EmoteController.postUpdate(player);
		}
		EmoteController.retain(present);
	}
}
