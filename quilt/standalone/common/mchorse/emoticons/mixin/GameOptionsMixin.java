package mchorse.emoticons.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import mchorse.emoticons.client.KeyboardHandler;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public abstract class GameOptionsMixin {
	@Shadow @Final @Mutable public KeyBinding[] allKeys;
	@Unique private boolean emoticons$registered;

	@Inject(method = "load", at = @At("HEAD"))
	private void emoticons$keys(CallbackInfo ci) {
		if (emoticons$registered) return;
		ArrayList<KeyBinding> keys = new ArrayList<>(Arrays.asList(allKeys));
		KeyboardHandler.init(keys::add);
		allKeys = keys.toArray(new KeyBinding[0]);
		emoticons$registered = true;
	}
}
