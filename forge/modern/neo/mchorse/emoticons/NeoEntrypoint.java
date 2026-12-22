package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import mchorse.emoticons.network.Transport;
import net.minecraft.server.network.ServerPlayerEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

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
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> EmoteNetwork.tick());
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> EmoteNetwork.clear());
	}
}
