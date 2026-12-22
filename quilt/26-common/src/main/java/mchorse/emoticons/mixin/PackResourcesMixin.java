package mchorse.emoticons.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VanillaPackResourcesBuilder.class)
public abstract class PackResourcesMixin {
    @Inject(method = "pushJarResources", at = @At("RETURN"))
    private void emoticons$assets(CallbackInfoReturnable<VanillaPackResourcesBuilder> cir) {
        var assets = FabricLoader.getInstance().getModContainer("emoticons").orElseThrow().findPath("assets").orElseThrow();
        cir.getReturnValue().exposeNamespace("emoticons", "mclib").pushAssetPath(PackType.CLIENT_RESOURCES, assets);
    }
}
