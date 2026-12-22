package mchorse.emoticons.api.animation.model;

import mchorse.emoticons.skin_n_bones.api.animation.AnimationMesh;
import mchorse.emoticons.skin_n_bones.api.animation.AnimationMeshConfig;
import mchorse.emoticons.skin_n_bones.api.animation.model.AnimatorController;
import mchorse.emoticons.skin_n_bones.api.animation.model.AnimatorHeldItemConfig;
import mchorse.emoticons.skin_n_bones.api.bobj.BOBJArmature;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

public class AnimatorEmoticonsController extends AnimatorController {

	private static final int SLOT_FEET = 1;
	private static final int SLOT_LEGS = 2;
	private static final int SLOT_CHEST = 3;
	private static final int SLOT_HEAD = 4;

	public ItemStack itemSlot;
	public float itemSlotScale;

	public AnimatorEmoticonsController(String name, NbtCompound data) {
		super(name, data);
		this.itemSlot = null;
		this.itemSlotScale = 0.0f;
	}

	@Override
	public void renderAnimation(LivingEntity livingBase, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light, AnimationMesh mesh, float yaw,
			float partialTicks) {
		this.updateArmor(livingBase);
		super.renderAnimation(livingBase, matrices, vertexConsumers, light, mesh, yaw, partialTicks);
	}

	@Override
	protected void renderItems(LivingEntity livingBase, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light, BOBJArmature armature) {
		if (!this.userConfig.renderHeldItems) {
			return;
		}

		float scaleItems = this.userConfig.scaleItems;
		ItemStack heldItem = livingBase.getEquippedStack(EquipmentSlot.MAINHAND);
		ItemStack offItem = livingBase.getEquippedStack(EquipmentSlot.OFFHAND);

		if (this.itemSlot != null) {
			if (this.itemSlotScale > 0.0f) {
				for (AnimatorHeldItemConfig config : this.userConfig.rightHands.values()) {
					this.renderItem(livingBase, matrices, vertexConsumers, light, this.itemSlot, armature, config,
							net.minecraft.item.ModelTransformationMode.THIRD_PERSON_RIGHT_HAND, scaleItems * this.itemSlotScale);
				}
			}
		} else {
			if (heldItem != null && this.userConfig.rightHands != null) {
				for (AnimatorHeldItemConfig config : this.userConfig.rightHands.values()) {
					this.renderItem(livingBase, matrices, vertexConsumers, light, heldItem, armature, config,
							net.minecraft.item.ModelTransformationMode.THIRD_PERSON_RIGHT_HAND, scaleItems);
				}
			}
			if (offItem != null && this.userConfig.leftHands != null) {
				for (AnimatorHeldItemConfig config : this.userConfig.leftHands.values()) {
					this.renderItem(livingBase, matrices, vertexConsumers, light, offItem, armature, config,
							net.minecraft.item.ModelTransformationMode.THIRD_PERSON_LEFT_HAND, scaleItems);
				}
			}
		}
	}

	private void updateArmor(LivingEntity livingBase) {
		AnimationMeshConfig helmet = this.userConfig.meshes.get("armor_helmet");
		AnimationMeshConfig chestplate = this.userConfig.meshes.get("armor_chest");
		AnimationMeshConfig leggings = this.userConfig.meshes.get("armor_leggings");
		AnimationMeshConfig feet = this.userConfig.meshes.get("armor_feet");

		if (helmet != null) {
			this.updateArmorSlot(helmet, livingBase, SLOT_HEAD);
		}
		if (chestplate != null) {
			this.updateArmorSlot(chestplate, livingBase, SLOT_CHEST);
		}
		if (leggings != null) {
			this.updateArmorSlot(leggings, livingBase, SLOT_LEGS);
		}
		if (feet != null) {
			this.updateArmorSlot(feet, livingBase, SLOT_FEET);
		}
	}

	private void updateArmorSlot(AnimationMeshConfig config, LivingEntity livingBase, int slot) {
		ItemStack stack = livingBase.getEquippedStack(getSlot(slot));

		EquippableComponent armor = stack.get(DataComponentTypes.EQUIPPABLE);

		if (armor != null && armor.slot() == getSlot(slot) && armor.assetId().isPresent() && !stack.contains(DataComponentTypes.GLIDER)) {
			Identifier asset = armor.assetId().get().getValue();
			config.visible = true;
			config.texture = Identifier.of(asset.getNamespace(), "textures/entity/equipment/"
					+ (slot == SLOT_LEGS ? "humanoid_leggings/" : "humanoid/") + asset.getPath() + ".png");
			config.color = DyedColorComponent.getColor(stack, -1);
		} else {
			config.visible = false;
			config.color = -1;
		}
	}

	private EquipmentSlot getSlot(int slot) {
		switch (slot) {
			case SLOT_HEAD:
				return EquipmentSlot.HEAD;
			case SLOT_CHEST:
				return EquipmentSlot.CHEST;
			case SLOT_LEGS:
				return EquipmentSlot.LEGS;
			case SLOT_FEET:
				return EquipmentSlot.FEET;
		}
		return EquipmentSlot.MAINHAND;
	}
}
