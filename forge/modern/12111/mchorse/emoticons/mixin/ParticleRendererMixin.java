package mchorse.emoticons.mixin;

import mchorse.emoticons.client.particles.ModelParticle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class ParticleRendererMixin {
	@Inject(method = "pushEntityRenders", at = @At("TAIL"))
	private void emoticons$particles(MatrixStack matrices, WorldRenderState state, OrderedRenderCommandQueue queue, CallbackInfo ci) {
		ModelParticle.renderAll(matrices, MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers());
	}
}
