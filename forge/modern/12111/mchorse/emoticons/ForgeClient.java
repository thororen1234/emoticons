package mchorse.emoticons;

import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;

public final class ForgeClient {
	public static void init() {
		RegisterKeyMappingsEvent.BUS.addListener(event -> ClientEvents.init(event::register));
		TickEvent.ClientTickEvent.Post.BUS.addListener(event -> ClientEvents.tick());
	}
}
