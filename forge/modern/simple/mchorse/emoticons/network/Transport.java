package mchorse.emoticons.network;

import net.minecraft.client.MinecraftClient;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraftforge.@network@.NetworkDirection;
import net.minecraftforge.@network@.NetworkRegistry;
import net.minecraftforge.@network@.PacketDistributor;
import net.minecraftforge.@network@.simple.SimpleChannel;
import java.util.Optional;
import java.util.UUID;

public final class Transport {
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new Identifier("emoticons", "emote"), () -> "1", version -> true, version -> true);

	public static void init() {
		CHANNEL.registerMessage(0, Request.class, (packet, buf) -> buf.writeString(packet.key, 128),
				buf -> new Request(buf.readString(128)), (packet, supplier) -> {
					net.minecraftforge.@network@.NetworkEvent.Context ctx = supplier.get();
					ServerPlayerEntity player = ctx.getSender();
					if (player != null) ctx.enqueueWork(() -> EmoteNetwork.receive(player, packet.key));
					ctx.setPacketHandled(true);
				}, Optional.of(NetworkDirection.PLAY_TO_SERVER));
		CHANNEL.registerMessage(1, Update.class, (packet, buf) -> {
			buf.writeUuid(packet.id);
			buf.writeString(packet.key, 128);
			buf.writeInt(packet.age);
		}, buf -> new Update(buf.readUuid(), buf.readString(128), buf.readInt()), (packet, supplier) -> {
			net.minecraftforge.@network@.NetworkEvent.Context ctx = supplier.get();
			ctx.enqueueWork(() -> ClientEmoteNetwork.receive(packet.id, packet.key, packet.age));
			ctx.setPacketHandled(true);
		}, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	private static boolean isRemotePresent(net.minecraft.network.ClientConnection connection) {
		return @remote@;
	}

	public static void request(String key) {
		net.minecraft.client.network.ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();
		if (handler != null && isRemotePresent(handler.getConnection())) CHANNEL.sendToServer(new Request(key));
	}

	public static void update(ServerPlayerEntity player, UUID id, String key, int age) {
		if (isRemotePresent(player.networkHandler.connection)) {
			CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Update(id, key, age));
		}
	}

	private static final class Request {
		final String key;
		Request(String key) { this.key = key; }
	}

	private static final class Update {
		final UUID id;
		final String key;
		final int age;

		Update(UUID id, String key, int age) {
			this.id = id;
			this.key = key;
			this.age = age;
		}
	}
}
