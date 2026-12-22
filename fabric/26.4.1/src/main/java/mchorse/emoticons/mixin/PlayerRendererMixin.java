package mchorse.emoticons.mixin;

import mchorse.emoticons.ClientConfig;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.capabilities.cosmetic.ICosmetic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class PlayerRendererMixin {
	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
	private void emoticons$render(LivingEntityRenderState renderState, PoseStack matrices,
			SubmitNodeCollector queue, net.minecraft.client.renderer.state.level.CameraRenderState camera, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gui.screen() instanceof mchorse.emoticons.client.gui.GuiEmotes gui && renderState == gui.preview) {
			gui.controller.renderOnScreen(mc.player, matrices, queue, 0xF000F0, 0, 0, 1, 0);
			ci.cancel();
			return;
		}
		if (!(renderState instanceof AvatarRenderState playerState) || mc.level == null
				|| !(mc.level.getEntity(playerState.id) instanceof AbstractClientPlayer entity)) return;
		if (entity.isSpectator() || entity.isInvisible() || entity.isSleeping()) return;
		ICosmetic state = EmoteController.get(entity);
		if ((state.getEmote() != null || !ClientConfig.instance.disableAnimations)
				&& state.render(entity, matrices, queue, renderState.lightCoords, renderState.bodyRot,
						mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))) {
			ci.cancel();
		}
	}
}
