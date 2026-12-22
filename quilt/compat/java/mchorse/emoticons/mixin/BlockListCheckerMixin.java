package mchorse.emoticons.mixin;

import com.mojang.patchy.MojangBlockListSupplier;
import java.util.ServiceLoader;
import mchorse.emoticons.PatchyClassLoader;
import net.minecraft.client.network.BlockListChecker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockListChecker.class)
public interface BlockListCheckerMixin {
	@Redirect(method = "create", at = @At(value = "INVOKE", target = "Ljava/util/ServiceLoader;load(Ljava/lang/Class;)Ljava/util/ServiceLoader;", remap = false))
	private static <S> ServiceLoader<S> emoticons$loadProviders(Class<S> service) {
		Class<?> provider = MojangBlockListSupplier.class;
		ClassLoader loader = service.getClassLoader();
		if (!service.isAssignableFrom(provider)) {
			loader = new PatchyClassLoader(provider.getProtectionDomain().getCodeSource().getLocation(), loader);
		}
		return ServiceLoader.load(service, loader);
	}
}
