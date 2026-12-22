package mchorse.emoticons;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "emoticons", dist = Dist.CLIENT)
public final class NeoClient {
	public NeoClient(IEventBus bus) {
		bus.addListener((RegisterKeyMappingsEvent event) -> ClientEvents.init(event::register));
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> ClientEvents.tick());
	}
}
