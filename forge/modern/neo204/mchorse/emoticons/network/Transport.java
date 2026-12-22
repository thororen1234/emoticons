package mchorse.emoticons.network;

import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class Transport {
	public static void init(RegisterPayloadHandlerEvent event) {
		var registrar = event.registrar("emoticons").versioned("1").optional();
		registrar.play(Request.ID, buf -> new Request(buf.readString(128)), handler -> handler.server((packet, ctx) ->
				ctx.workHandler().execute(() -> ctx.player().ifPresent(player -> EmoteNetwork.receive((ServerPlayerEntity) player, packet.key)))));
		registrar.play(Update.ID, buf -> new Update(buf.readUuid(), buf.readString(128), buf.readInt()), handler -> handler.client((packet, ctx) ->
				ctx.workHandler().execute(() -> ClientEmoteNetwork.receive(packet.player, packet.key, packet.age))));
	}

	public static void request(String key) {
		var handler = MinecraftClient.getInstance().getNetworkHandler();
		if (handler != null && NetworkRegistry.getInstance().isConnected(handler, Request.ID)) {
			PacketDistributor.SERVER.noArg().send(new Request(key));
		}
	}

	public static void update(ServerPlayerEntity player, UUID id, String key, int age) {
		if (NetworkRegistry.getInstance().isConnected(player.networkHandler, Update.ID)) {
			PacketDistributor.PLAYER.with(player).send(new Update(id, key, age));
		}
	}

	private record Request(String key) implements CustomPayload {
		static final Identifier ID = new Identifier("emoticons", "request");

		public Identifier id() { return ID; }

		public void write(PacketByteBuf buf) {
			buf.writeString(key, 128);
		}
	}

	private record Update(UUID player, String key, int age) implements CustomPayload {
		static final Identifier ID = new Identifier("emoticons", "update");

		public Identifier id() { return ID; }

		public void write(PacketByteBuf buf) {
			buf.writeUuid(player);
			buf.writeString(key, 128);
			buf.writeInt(age);
		}
	}
}
