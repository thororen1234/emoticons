package mchorse.emoticons.network;

import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class Transport {
	private static final SimpleChannel CHANNEL = ChannelBuilder.named("emoticons:emote").optional().simpleChannel();

	public static void init() {
		CHANNEL.messageBuilder(Request.class, NetworkDirection.PLAY_TO_SERVER)
				.encoder((packet, buf) -> buf.writeString(packet.key, 128))
				.decoder(buf -> new Request(buf.readString(128)))
				.consumerMainThread((packet, ctx) -> EmoteNetwork.receive(ctx.getSender(), packet.key))
				.add();
		CHANNEL.messageBuilder(Update.class, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((packet, buf) -> {
					buf.writeUuid(packet.id);
					buf.writeString(packet.key, 128);
					buf.writeInt(packet.age);
				})
				.decoder(buf -> new Update(buf.readUuid(), buf.readString(128), buf.readInt()))
				.consumerMainThread((packet, ctx) -> ClientEmoteNetwork.receive(packet.id, packet.key, packet.age))
				.add();
		@buildChannel@
	}

	public static void request(String key) {
		var handler = MinecraftClient.getInstance().getNetworkHandler();
		if (handler != null && CHANNEL.isRemotePresent(handler.getConnection())) {
			CHANNEL.send(new Request(key), PacketDistributor.SERVER.noArg());
		}
	}

	public static void update(ServerPlayerEntity player, UUID id, String key, int age) {
		if (CHANNEL.isRemotePresent(player.networkHandler.getConnection())) {
			CHANNEL.send(new Update(id, key, age), PacketDistributor.PLAYER.with(player));
		}
	}

	private record Request(String key) {}
	private record Update(UUID id, String key, int age) {}
}
