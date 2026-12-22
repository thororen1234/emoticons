package mchorse.emoticons.platform;

import java.nio.file.Path;
import net.minecraft.resources.Identifier;
import mchorse.emoticons.mixin.ConnectionAccess;
import mchorse.emoticons.network.EmoteCatalog;
import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

@Mod("emoticons")
public final class Platform {
	public static final Identifier UPDATE_CHANNEL = Identifier.fromNamespaceAndPath("emoticons", "update");

	static final SimpleChannel CHANNEL = ChannelBuilder.named("emoticons:emote").optional().simpleChannel();

	public Platform() {
		EmoteCatalog.loadCustom();
		CHANNEL.messageBuilder(EmoteNetwork.Request.class, NetworkDirection.PLAY_TO_SERVER)
				.codec(EmoteNetwork.Request.CODEC.cast())
				.consumerMainThread((packet, ctx) -> EmoteNetwork.receive(ctx.getSender(), packet)).add();
		CHANNEL.messageBuilder(EmoteNetwork.Update.class, NetworkDirection.PLAY_TO_CLIENT)
				.codec(EmoteNetwork.Update.CODEC.cast())
				.consumerMainThread((packet, ctx) -> ClientPlatform.receive(packet)).add();
		CHANNEL.build();
		if (FMLEnvironment.dist.isClient()) ClientPlatform.init();
	}

	public static void send(ServerPlayer player, EmoteNetwork.Update update) {
		if (CHANNEL.isRemotePresent(((ConnectionAccess) player.connection).emoticons$connection())) {
			CHANNEL.send(update, PacketDistributor.PLAYER.with(player));
		}
	}

	public static Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}
}
