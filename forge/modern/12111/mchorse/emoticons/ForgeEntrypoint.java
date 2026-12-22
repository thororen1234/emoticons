package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.Transport;
import net.minecraft.server.network.ServerPlayerEntity;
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
		PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.join(player);
		});
		PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.leave(player);
		});
		TickEvent.ServerTickEvent.Post.BUS.addListener(event -> EmoteNetwork.tick());
		ServerStoppedEvent.BUS.addListener(event -> EmoteNetwork.clear());
		if (FMLEnvironment.dist.isClient()) ForgeClient.init();
	}
}
