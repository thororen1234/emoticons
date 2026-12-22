package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.Transport;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.@stopped@;

@Mod("emoticons")
public final class ForgeEntrypoint {
	public ForgeEntrypoint() {
		EmoteCatalog.loadCustom();
		Transport.init();
		MinecraftForge.EVENT_BUS.addListener(this::join);
		MinecraftForge.EVENT_BUS.addListener(this::leave);
		MinecraftForge.EVENT_BUS.addListener(this::tick);
		MinecraftForge.EVENT_BUS.addListener(this::stop);
		if (FMLEnvironment.dist.isClient()) ForgeClient.init();
	}

	private void join(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.@player@() instanceof ServerPlayerEntity) EmoteNetwork.join((ServerPlayerEntity) event.@player@());
	}

	private void leave(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.@player@() instanceof ServerPlayerEntity) EmoteNetwork.leave((ServerPlayerEntity) event.@player@());
	}

	private void tick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) EmoteNetwork.tick();
	}

	private void stop(@stopName@ event) {
		EmoteNetwork.clear();
	}
}
