package mchorse.emoticons.client.particles;

import net.minecraft.resources.Identifier;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public abstract class ModelParticle extends Particle {
	private static final java.util.List<ModelParticle> particles = new java.util.ArrayList<>();

	public static void init() {
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> {
			Minecraft client = Minecraft.getInstance();
			particles.removeIf(particle -> !particle.isAlive() || particle.level != client.level);
			for (ModelParticle particle : particles) {
				particle.renderCustom(context.poseStack(), context.bufferSource(), client.gameRenderer.getMainCamera(),
						client.getDeltaTracker().getGameTimeDeltaPartialTick(false));
			}
		});
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> particles.clear());
	}

	@Override
	public ParticleRenderType getGroup() {
		return ParticleRenderType.NO_RENDER;
	}

	public static final Identifier PARTICLES = Identifier.fromNamespaceAndPath("emoticons", "textures/particles.png");
	private final ModelPart model;
	private final float scale;

	protected ModelParticle(ClientLevel world, double x, double y, double z, double velocityY, float scale,
			ModelPart model) {
		super(world, x, y, z);
		gravity = 0.5F;
		lifetime = 20 + random.nextInt(10);
		xd = random.nextFloat() * 0.05F;
		zd = random.nextFloat() * 0.05F;
		this.yd = velocityY;
		this.scale = scale;
		this.model = model;
		particles.add(this);
	}

	protected static ModelPart createModel(int textureU, int textureV) {
		java.util.List<ModelPart.Cube> cuboids = new java.util.ArrayList<>();
		cuboids.add(new ModelPart.Cube(textureU, textureV, -0.5F, -0.5F, 0.5F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, false, 64.0F, 64.0F, java.util.EnumSet.allOf(net.minecraft.core.Direction.class)));
		return new ModelPart(cuboids, java.util.Collections.emptyMap());
	}

	private void renderCustom(PoseStack matrices, MultiBufferSource vertexConsumers, Camera camera, float partialTicks) {
		float remaining = lifetime - age - partialTicks;
		float shrink = Math.max(0, Math.min(1, remaining / 5F));
		if (shrink == 0) return;

		Vec3 cameraPos = camera.position();
		double dx = Mth.lerp((double) partialTicks, xo, x) - cameraPos.x();
		double dy = Mth.lerp((double) partialTicks, yo, y) - cameraPos.y();
		double dz = Mth.lerp((double) partialTicks, zo, z) - cameraPos.z();

		VertexConsumer consumer = vertexConsumers.getBuffer(RenderTypes.entityCutout(PARTICLES));

		matrices.pushPose();
		matrices.translate(dx, dy, dz);
		float size = scale * shrink;
		matrices.scale(size, size, size);
		model.render(matrices, consumer, getLightCoords(partialTicks), OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}
