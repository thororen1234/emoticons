package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.Transport;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("emoticons")
public final class ForgeEntrypoint {
	public ForgeEntrypoint() {
		EmoteCatalog.loadCustom();
		Transport.init();
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.join(player);
		});
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.leave(player);
		});
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent.Post event) -> EmoteNetwork.tick());
		MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> EmoteNetwork.clear());
		if (FMLEnvironment.dist.isClient()) ForgeClient.init();
	}
}
