package mchorse.emoticons.network;

import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Transport {
	public static void init(RegisterPayloadHandlersEvent event) {
		var registrar = event.registrar("1").optional();
		registrar.playToServer(Request.ID, Request.CODEC,
				(packet, ctx) -> EmoteNetwork.receive((ServerPlayerEntity) ctx.player(), packet.key));
		registrar.playToClient(Update.ID, Update.CODEC,
				(packet, ctx) -> ClientEmoteNetwork.receive(packet.id, packet.key, packet.age));
	}

	public static void request(String key) {
		var connection = MinecraftClient.getInstance().getNetworkHandler();
		if (connection != null && NetworkRegistry.hasChannel(connection, Request.ID.id())) {
			@clientDistributor@.sendToServer(new Request(key));
		}
	}

	public static void update(ServerPlayerEntity player, UUID id, String key, int age) {
		if (NetworkRegistry.hasChannel(player.networkHandler, Update.ID.id())) {
			PacketDistributor.sendToPlayer(player, new Update(id, key, age));
		}
	}

	public record Request(String key) implements CustomPayload {
		public static final Id<Request> ID = new Id<>(Identifier.of("emoticons", "request"));
		public static final PacketCodec<PacketByteBuf, Request> CODEC = PacketCodec.of(
				(payload, buffer) -> buffer.writeString(payload.key, 128),
				buffer -> new Request(buffer.readString(128)));

		@Override
		public Id<Request> getId() {
			return ID;
		}
	}
	public record Update(UUID id, String key, int age) implements CustomPayload {
		public static final Id<Update> ID = new Id<>(Identifier.of("emoticons", "update"));
		public static final PacketCodec<PacketByteBuf, Update> CODEC = PacketCodec.of(
				(payload, buffer) -> { buffer.writeUuid(payload.id); buffer.writeString(payload.key, 128); buffer.writeInt(payload.age); },
				buffer -> new Update(buffer.readUuid(), buffer.readString(128), buffer.readInt()));

		@Override
		public Id<Update> getId() {
			return ID;
		}
	}
}
