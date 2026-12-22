package mchorse.emoticons.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.emoticons.client.particles.ModelParticle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void emoticons$particles(PoseStack poses, LevelRenderState level, SubmitNodeCollector collector, CallbackInfo ci) {
        ModelParticle.renderAll(poses, collector);
    }
}
