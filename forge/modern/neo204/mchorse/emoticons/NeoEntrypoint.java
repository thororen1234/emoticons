package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.Transport;
import net.minecraft.server.network.ServerPlayerEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("emoticons")
public final class NeoEntrypoint {
	public NeoEntrypoint(IEventBus bus) {
		EmoteCatalog.loadCustom();
		bus.addListener(Transport::init);
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.join(player);
		});
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
			if (event.getEntity() instanceof ServerPlayerEntity player) EmoteNetwork.leave(player);
		});
		NeoForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
			if (event.phase == TickEvent.Phase.END) EmoteNetwork.tick();
		});
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> EmoteNetwork.clear());
		if (FMLEnvironment.dist.isClient()) initClient(bus);
	}

	private static void initClient(IEventBus bus) {
		bus.addListener((RegisterKeyMappingsEvent event) -> ClientEvents.init(event::register));
		NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase == TickEvent.Phase.END) ClientEvents.tick();
		});
	}
}
