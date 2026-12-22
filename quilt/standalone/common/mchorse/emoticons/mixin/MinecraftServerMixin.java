package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void emoticons$tick(CallbackInfo ci) {
		EmoteNetwork.tick((MinecraftServer) (Object) this);
	}

	@Inject(method = "shutdown", at = @At("HEAD"))
	private void emoticons$stop(CallbackInfo ci) {
		EmoteNetwork.clear();
	}
}
