package mchorse.emoticons.skin_n_bones.api.animation.model;

import mchorse.emoticons.skin_n_bones.api.animation.Animation;
import mchorse.emoticons.skin_n_bones.api.animation.AnimationManager;
import mchorse.emoticons.skin_n_bones.api.animation.AnimationMesh;
import mchorse.emoticons.skin_n_bones.api.bobj.BOBJArmature;
import mchorse.emoticons.skin_n_bones.api.bobj.BOBJBone;
import mchorse.mclib.client.render.RenderLightmap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Quaternionf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.Item;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.vecmath.Matrix4f;
import javax.vecmath.Quat4f;
import javax.vecmath.Vector4f;
import java.nio.FloatBuffer;
import net.minecraft.world.entity.EquipmentSlot;

public class AnimatorController {
	private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
	private static final float[] MATRIX_ARRAY = new float[16];
	public static final IAnimatorFactory DEFAULT_FACTORY = Animator::new;

	public static final float ENTITY_RENDER_Y_OFFSET = 24.0f * 0.0625f + 0.0078125f;

	public IAnimatorFactory factory;
	public Animation animation;
	public IAnimator animator;
	public ActionPlayback emote;
	public AnimatorConfigEntry config;
	public AnimatorConfig userConfig;
	public long lastModified;
	public int checkConfig;
	public String animationName;
	public CompoundTag userData;
	private final Minecraft mc;
	private final Vector4f result;
	private final Matrix4f rotate;

	public AnimatorController(String name, CompoundTag data) {
		this.factory = DEFAULT_FACTORY;
		this.userConfig = new AnimatorConfig();
		this.result = new Vector4f();
		this.rotate = new Matrix4f();
		this.refresh(name, data);
		this.mc = Minecraft.getInstance();
	}

	public Vector4f calcPosition(LivingEntity livingBase, BOBJBone bone, float x, float y, float z,
			float partialTicks) {
		this.result.set(x, y, z, 1.0f);
		bone.mat.transform(this.result);
		this.rotate.setIdentity();
		this.rotate.rotY((180.0f - livingBase.yBodyRot + 180.0f) / 180.0f * (float) Math.PI);
		this.rotate.transform(this.result);
		this.result.scale(0.9375f);

		float x2 = (float) (livingBase.xOld + (livingBase.getX() - livingBase.xOld) * partialTicks);
		float y2 = (float) (livingBase.yOld + (livingBase.getY() - livingBase.yOld) * partialTicks);
		float z2 = (float) (livingBase.zOld + (livingBase.getZ() - livingBase.zOld) * partialTicks);

		this.result.x += x2;
		this.result.y += y2;
		this.result.z += z2;

		return this.result;
	}

	public void setEmote(ActionPlayback playback) {
		this.emote = playback;
		if (this.animator != null) {
			this.animator.setEmote(playback);
		}
	}

	public void refresh(String key, CompoundTag compound) {
		this.animation = null;
		this.animator = null;
		this.animationName = key;
		this.userData = compound;
	}

	public void renderOnScreen(Player player, PoseStack matrices, SubmitNodeCollector queue,
			int light, int x, int y, float scale, float partialTicks) {
		this.fetchAnimation();

		if (this.animation != null && this.animation.meshes.size() > 0) {

			float guiScale = this.userConfig.scaleGui;
			matrices.pushPose();
			matrices.translate((float) x, (float) y, 0.0f);
			matrices.scale(scale * guiScale, scale * guiScale, scale * guiScale);

			float prevYawHead = player.yHeadRot;
			float prevPrevYawHead = player.yHeadRotO;
			float lastPitch = player.getXRot(1.0f);
			float prevPrevPitch = player.getXRot(0.0f);

			player.yHeadRotO = 0.0f;
			player.yHeadRot = 0.0f;
			player.setXRot(0.0f);
			player.setXRot(0.0f);

			this.renderAnimation(player, matrices, queue, light, this.animation.meshes.get(0), 0.0f, 0.0f);

			player.yHeadRot = prevYawHead;
			player.yHeadRotO = prevPrevYawHead;
			player.setXRot(lastPitch);
			player.setXRot(prevPrevPitch);

			matrices.popPose();
		}
	}

	public void render(LivingEntity livingBase, PoseStack matrices, SubmitNodeCollector queue,
			int light, float entityYaw, float partialTicks) {
		if (this.animation != null && this.animation.meshes.size() > 0) {

			float yaw = livingBase.yBodyRotO + (livingBase.yBodyRot - livingBase.yBodyRotO) * partialTicks;

			if (livingBase.isPassenger()) {
				Entity ridingEntity = livingBase.getRootVehicle();

				if (ridingEntity instanceof LivingEntity) {
					LivingEntity riddenLiving = (LivingEntity) ridingEntity;
					yaw = riddenLiving.yBodyRotO + (riddenLiving.yBodyRot - riddenLiving.yBodyRotO) * partialTicks;
				} else {
					yaw = 0;
				}

				if (ridingEntity instanceof AbstractMinecart) {
					yaw += 90.0f;
				}
			}

			float scale = this.userConfig.scale;
			matrices.pushPose();

			if (livingBase.isShiftKeyDown() && !livingBase.isSleeping() && !livingBase.isPassenger()) {
				matrices.translate(0.0, 0.125, 0.0);
			}

			matrices.scale(scale, scale, scale);

			if (livingBase.isSleeping()) {
				matrices.mulPose(Axis.YP.rotationDegrees(270.0f));
			} else {
				matrices.mulPose(Axis.YP.rotationDegrees(180.0f - (yaw - 180.0f)));
			}

			this.renderAnimation(livingBase, matrices, queue, light, this.animation.meshes.get(0), yaw,
					partialTicks);
			matrices.popPose();
		}
	}

	public void renderAnimation(LivingEntity livingBase, PoseStack matrices, SubmitNodeCollector queue,
			int light, AnimationMesh mesh, float yaw, float partialTicks) {
		BOBJArmature armature = mesh.armature;
		if (this.animator != null && this.animator.isRagdoll()) {
			armature = mchorse.emoticons.ClientProxy.ragdoll;
		}
		this.setupBoneMatrices(livingBase, armature, yaw, partialTicks);

		for (AnimationMesh animationMesh : this.animation.meshes) {
			animationMesh.currentArmature = armature;
			animationMesh.updateMesh();
		}

		this.animation.render(this.userConfig.meshes, matrices, queue, light);

		this.renderItems(livingBase, matrices, queue, light, armature);
		this.renderHead(livingBase, matrices, queue, light, armature.bones.get(this.userConfig.head));
	}

	public void setupBoneMatrices(LivingEntity livingBase, BOBJArmature armature, float yaw, float partialTicks) {
		for (BOBJBone bone : armature.orderedBones) {
			bone.reset();
		}

		this.setupBoneTransformations(livingBase, armature, yaw, partialTicks);

		for (BOBJBone bone : armature.orderedBones) {
			armature.matrices[bone.index] = bone.compute();
		}
	}

	protected void setupBoneTransformations(LivingEntity livingBase, BOBJArmature armature, float yaw,
			float partialTicks) {
		BOBJBone head = armature.bones.get(this.userConfig.head);

		if (head != null) {
			float yawHead = livingBase.yHeadRotO + (livingBase.yHeadRot - livingBase.yHeadRotO) * partialTicks;
			float pitch = livingBase.getXRot(0.0f) + (livingBase.getXRot(1.0f) - livingBase.getXRot(0.0f)) * partialTicks;

			yawHead = (yaw - yawHead) / 180.0f * (float) Math.PI;

			head.rotateX = pitch / 180.0f * (float) Math.PI;
			head.rotateY = yawHead;
		}

		if (this.animator != null) {
			this.animator.applyActions(armature, partialTicks);
		}
	}

	protected void renderHead(LivingEntity entity, PoseStack matrices, SubmitNodeCollector queue,
			int light, BOBJBone head) {
		ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);

		if (stack != null && head != null && queue != null) {
			if (!stack.isEmpty() && !stack.has(DataComponents.EQUIPPABLE)) {
				matrices.pushPose();
				applyBoneMatrix(matrices, head.mat);
				matrices.translate(0.0f, 0.25f, 0.0f);
				matrices.mulPose(Axis.YP.rotationDegrees(180.0f));
				matrices.scale(0.625f, 0.625f, 0.625f);
				ItemStackRenderState item = new ItemStackRenderState();
				mc.getItemModelResolver().updateForLiving(item, stack, ItemDisplayContext.HEAD, entity);
				item.submit(matrices, queue, light, OverlayTexture.NO_OVERLAY, 0);
				matrices.popPose();
			}
		}
	}

	protected void renderItems(LivingEntity livingBase, PoseStack matrices, SubmitNodeCollector queue,
			int light, BOBJArmature armature) {
		if (!this.userConfig.renderHeldItems) {
			return;
		}

		float scale = this.userConfig.scaleItems;
		ItemStack mainItem = livingBase.getItemBySlot(EquipmentSlot.MAINHAND);
		ItemStack offItem = livingBase.getItemBySlot(EquipmentSlot.OFFHAND);

		if (mainItem != null && this.userConfig.rightHands != null) {
			for (AnimatorHeldItemConfig config : this.userConfig.rightHands.values()) {
				this.renderItem(livingBase, matrices, queue, light, mainItem, armature, config, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, scale);
			}
		}

		if (offItem != null && this.userConfig.leftHands != null) {
			for (AnimatorHeldItemConfig config : this.userConfig.leftHands.values()) {
				this.renderItem(livingBase, matrices, queue, light, offItem, armature, config, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, scale);
			}
		}
	}

	public void renderItem(LivingEntity livingBase, PoseStack matrices, SubmitNodeCollector queue,
			int light, ItemStack stack, BOBJArmature armature, AnimatorHeldItemConfig config, Object type,
			float scale) {
		boolean left = type == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
		BOBJBone bone = armature.bones.get(config.boneName);
		if (bone == null || queue == null)
			return;
		matrices.pushPose();
		try {
			applyBoneMatrix(matrices, bone.mat);
			matrices.translate(config.x, config.y, config.z);
			matrices.scale((left ? -scale : scale) * config.scaleX, scale * config.scaleY, scale * config.scaleZ);
			matrices.mulPose(Axis.XP.rotationDegrees(config.rotateX));
			matrices.mulPose(Axis.YP.rotationDegrees(config.rotateY));
			matrices.mulPose(Axis.ZP.rotationDegrees(config.rotateZ));
			ItemStackRenderState item = new ItemStackRenderState();
			mc.getItemModelResolver().updateForLiving(item, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, livingBase);
			item.submit(matrices, queue, light, OverlayTexture.NO_OVERLAY, 0);
		} finally {
			matrices.popPose();
		}
	}

	public static void applyBoneMatrix(PoseStack matrices, Matrix4f matrix) {
		javax.vecmath.Vector3f translation = new javax.vecmath.Vector3f();
		matrix.get(translation);

		Quat4f rotation = new Quat4f();
		matrix.get(rotation);

		float scale = matrix.getScale();

		matrices.translate(translation.x, translation.y, translation.z);
		matrices.mulPose(new Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w));
		matrices.scale(scale, scale, scale);
	}

	public void setupMatrix(PoseStack matrices) {
		MATRIX_BUFFER.clear();
		matrices.last().pose().get(MATRIX_BUFFER);
		MATRIX_BUFFER.flip();
		GL11.glMultMatrixf(MATRIX_BUFFER);
	}
	public void update(LivingEntity entity) {
		this.fetchAnimation();

		if (this.animator != null) {
			this.watchConfig();
			this.animator.update(entity);
		}
	}

	protected void watchConfig() {
		++this.checkConfig;

		if (this.checkConfig > 10) {
			this.checkConfig = 0;

			if (this.lastModified < this.config.lastModified) {
				this.animation = null;
				this.fetchAnimation();
			}
		}
	}

	public void fetchAnimation() {
		if (this.animation != null) {
			return;
		}

		Animation animation = AnimationManager.INSTANCE.getAnimation(this.animationName);

		if (animation != null) {
			this.animation = animation;
			this.config = AnimationManager.INSTANCE.getConfig(animation.name);
			this.userConfig.copy(this.config.config);
			this.userConfig.fromNBT(this.userData);
			this.animator = this.factory.createAnimator(this);
			this.animator.setEmote(this.emote);
			this.lastModified = this.config.lastModified;
		}
	}
}
