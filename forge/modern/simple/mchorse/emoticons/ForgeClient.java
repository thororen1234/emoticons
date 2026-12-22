package mchorse.emoticons;

import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.capabilities.cosmetic.ICosmetic;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.@keyEvent@;

public final class ForgeClient {
	public static void init() {
		FMLJavaModLoadingContext.get().getModEventBus().addListener(ForgeClient::keys);
		MinecraftForge.EVENT_BUS.addListener(ForgeClient::tick);
		MinecraftForge.EVENT_BUS.addListener(ForgeClient::render);
	}

	private static void keys(@keyType@ event) {
		ClientEvents.init(@register@);
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) ClientEvents.tick();
	}

	private static void render(RenderPlayerEvent.Pre event) {
		if (!(event.@player@() instanceof AbstractClientPlayerEntity)) return;
		AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) event.@player@();
		if (player.isSpectator() || player.isInvisible() || player.isSleeping()) return;
		ICosmetic state = EmoteController.get(player);
		float delta = event.@partial@();
		if ((state.getEmote() != null || !ClientConfig.instance.disableAnimations)
				&& state.render(player, event.@pose@(), event.@buffers@(), event.@light@(), player.getYaw(delta), delta)) {
			event.setCanceled(true);
		}
	}
}
