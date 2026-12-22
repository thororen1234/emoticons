package mchorse.emoticons.common.emotes;

import mchorse.emoticons.api.animation.model.AnimatorEmoticonsController;
import mchorse.emoticons.skin_n_bones.api.bobj.BOBJArmature;
import mchorse.emoticons.utils.Time;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import javax.vecmath.Vector4f;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ItemParticleOption;

public class DisgustedEmote extends Emote {
	public DisgustedEmote(String name, int duration, boolean looping) {
		super(name, duration, looping);
	}

	@Override
	public void progressAnimation(LivingEntity entity, BOBJArmature armature, AnimatorEmoticonsController animator,
			int tick, float partial) {
		super.progressAnimation(entity, armature, animator, tick, partial);

		if (tick >= Time.toTicks(117) && tick < Time.toTicks(140)) {
			for (int i = 0; i < 10; i++) {
				Vector4f result = animator.calcPosition(entity, armature.bones.get("head"), 0, 0.125F, 0.25F, partial);

				entity.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM,
						Items.DYE.pick(net.minecraft.world.item.DyeColor.GREEN)), result.x + this.rand(0.1F), result.y,
						result.z + this.rand(0.1F), this.rand(0.05F), -0.125F, this.rand(0.05F));
			}
		}
	}
}
