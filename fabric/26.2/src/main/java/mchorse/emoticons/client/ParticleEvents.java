package mchorse.emoticons.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import mchorse.emoticons.client.particles.ModelParticle;

public final class ParticleEvents {
	public static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> ModelParticle.renderAll(context.poseStack(), context.submitNodeCollector()));
	}
}
