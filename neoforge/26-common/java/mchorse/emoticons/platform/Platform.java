package mchorse.emoticons.platform;

import java.nio.file.Path;
import net.minecraft.resources.Identifier;
import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;

@Mod("emoticons")
public final class Platform {
	public static final Identifier UPDATE_CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "update");

	public Platform(IEventBus bus) {
		EmoteCatalog.loadCustom();
		bus.addListener(RegisterPayloadHandlersEvent.class, event -> {
			var registrar = event.registrar("1").optional();
			registrar.playToServer(EmoteNetwork.Request.ID, EmoteNetwork.Request.CODEC,
					(packet, ctx) -> EmoteNetwork.receive((ServerPlayer) ctx.player(), packet));
			registrar.playToClient(EmoteNetwork.Update.ID, EmoteNetwork.Update.CODEC,
					(packet, ctx) -> ClientPlatform.receive(packet));
		});
		if (FMLEnvironment.getDist().isClient()) ClientPlatform.init(bus);
	}

	public static void send(ServerPlayer player, EmoteNetwork.Update update) {
		if (NetworkRegistry.hasChannel((ICommonPacketListener) player.connection, update.type().id())) PacketDistributor.sendToPlayer(player, update);
	}

	public static Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}
}
