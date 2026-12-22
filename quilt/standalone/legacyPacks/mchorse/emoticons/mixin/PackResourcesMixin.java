package mchorse.emoticons.mixin;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DefaultResourcePack.class)
public abstract class PackResourcesMixin {
	@Unique
	private static boolean emoticons$asset(ResourceType type, Identifier id) {
		return type == ResourceType.CLIENT_RESOURCES && ("emoticons".equals(id.getNamespace()) || "mclib".equals(id.getNamespace()));
	}

	@Inject(method = "getNamespaces", at = @At("RETURN"), cancellable = true)
	private void emoticons$namespaces(ResourceType type, CallbackInfoReturnable<Set<String>> cir) {
		if (type != ResourceType.CLIENT_RESOURCES) return;
		Set<String> namespaces = new HashSet<>(cir.getReturnValue());
		namespaces.add("emoticons");
		namespaces.add("mclib");
		cir.setReturnValue(namespaces);
	}

	@Inject(method = "contains(Lnet/minecraft/resource/ResourceType;Lnet/minecraft/util/Identifier;)Z", at = @At("HEAD"), cancellable = true)
	private void emoticons$contains(ResourceType type, Identifier id, CallbackInfoReturnable<Boolean> cir) {
		if (emoticons$asset(type, id)) {
			cir.setReturnValue(getClass().getResource("/assets/" + id.getNamespace() + "/" + id.getPath()) != null);
		}
	}

	@Inject(method = "open(Lnet/minecraft/resource/ResourceType;Lnet/minecraft/util/Identifier;)Ljava/io/InputStream;", at = @At("HEAD"), cancellable = true)
	private void emoticons$open(ResourceType type, Identifier id, CallbackInfoReturnable<InputStream> cir) {
		if (!emoticons$asset(type, id)) return;
		InputStream stream = getClass().getResourceAsStream("/assets/" + id.getNamespace() + "/" + id.getPath());
		if (stream != null) cir.setReturnValue(stream);
	}
}
