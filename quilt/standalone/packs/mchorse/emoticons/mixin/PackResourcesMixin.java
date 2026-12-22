package mchorse.emoticons.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.DefaultResourcePackBuilder;
import net.minecraft.resource.ResourceType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DefaultResourcePackBuilder.class)
public abstract class PackResourcesMixin {
	@Inject(method = "withDefaultPaths", at = @At("RETURN"))
	private void emoticons$assets(CallbackInfoReturnable<DefaultResourcePackBuilder> cir) {
		var assets = FabricLoader.getInstance().getModContainer("emoticons").orElseThrow().findPath("assets").orElseThrow();
		cir.getReturnValue().withNamespaces("emoticons", "mclib").withPath(ResourceType.CLIENT_RESOURCES, assets);
	}
}
