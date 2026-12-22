package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public abstract class PlayerManagerMixin {
	@Shadow @Final private MinecraftServer server;

	@Inject(method = "onPlayerConnect", at = @At("TAIL"))
	private void emoticons$join(ClientConnection connection, ServerPlayerEntity player, CallbackInfo ci) {
		EmoteNetwork.join(player);
	}

	@Inject(method = "remove", at = @At("HEAD"))
	private void emoticons$leave(ServerPlayerEntity player, CallbackInfo ci) {
		EmoteNetwork.leave(server, player);
	}
}
