package mchorse.emoticons.capabilities.cosmetic;

import mchorse.emoticons.common.emotes.Emote;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;

public interface ICosmetic {
	public CosmeticMode getMode();

	public void setMode(CosmeticMode var1);

	public void setEmote(Emote var1, LivingEntity var2);

	public Emote getEmote();

	public void update(LivingEntity var1);

	public boolean render(LivingEntity entity, PoseStack matrices, SubmitNodeCollector queue,
			int light, float yaw, float tickDelta);
}
