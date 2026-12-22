package mchorse.emoticons.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.geom.ModelPart;

public class PopcornParticle extends ModelParticle {
	private static final ModelPart KERNEL_ONE = createModel(0, 2);
	private static final ModelPart KERNEL_TWO = createModel(0, 4);

	public PopcornParticle(ClientLevel world, double x, double y, double z, double velocityY) {
		super(world, x, y, z, velocityY, 0.75F, world.getRandom().nextBoolean() ? KERNEL_ONE : KERNEL_TWO);
		if (velocityY != 0) this.yd += random.nextDouble() * 0.1F;
	}
}
