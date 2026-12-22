package mchorse.emoticons.mixin;

import mchorse.emoticons.ClientProxy;
import mchorse.emoticons.ClientState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class ClientMixin {
	@Unique private boolean emoticons$ready;
	@Unique private boolean emoticons$connected;

	@Inject(method = "tick", at = @At("TAIL"))
	private void emoticons$tick(CallbackInfo ci) {
		Minecraft client = (Minecraft) (Object) this;
		if (!emoticons$ready) {
			new ClientProxy().init();
			emoticons$ready = true;
		}
		if (emoticons$connected && client.level == null) ClientState.clear();
		emoticons$connected = client.level != null;
		ClientState.tick(client);
	}
}
