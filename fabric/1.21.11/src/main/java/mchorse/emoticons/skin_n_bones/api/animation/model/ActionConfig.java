package mchorse.emoticons.skin_n_bones.api.animation.model;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.NbtElement;

public class ActionConfig {
	public String name = "";
	public boolean clamp = true;
	public boolean reset = true;
	public float speed = 1.0f;
	public float fade = 5.0f;
	public int tick = 0;

	public ActionConfig() {
	}

	public ActionConfig(String string) {
		this.name = string;
	}

	public ActionConfig copy() {
		ActionConfig config = new ActionConfig(this.name);
		config.clamp = this.clamp;
		config.reset = this.reset;
		config.speed = this.speed;
		config.fade = this.fade;
		config.tick = this.tick;
		return config;
	}

	public void fromNBT(NbtElement base) {
		if (base instanceof NbtCompound) {
			NbtCompound compound = (NbtCompound) base;
			if (compound.contains("Name")) {
				this.name = compound.getString("Name").orElse("");
			}
			if (compound.contains("Clamp")) {
				this.clamp = compound.getBoolean("Clamp").orElse(false);
			}
			if (compound.contains("Reset")) {
				this.reset = compound.getBoolean("Reset").orElse(false);
			}
			if (compound.contains("Speed")) {
				this.speed = compound.getFloat("Speed").orElse(0F);
			}
			if (compound.contains("Fade")) {
				this.fade = compound.getInt("Fade").orElse(0);
			}
			if (compound.contains("Tick")) {
				this.tick = compound.getInt("Tick").orElse(0);
			}
		} else if (base instanceof NbtString) {
			this.name = ((NbtString) base).value();
		}
	}

	public NbtElement toNBT() {
		if (!this.name.isEmpty() && this.isDefault()) {
			return NbtString.of(this.name);
		}
		NbtCompound compound = new NbtCompound();
		if (!this.name.isEmpty()) {
			compound.putString("Name", this.name);
		}
		if (!this.clamp) {
			compound.putBoolean("Clamp", this.clamp);
		}
		if (!this.reset) {
			compound.putBoolean("Reset", this.reset);
		}
		if (this.speed != 1.0f) {
			compound.putFloat("Speed", this.speed);
		}
		if (this.fade != 5.0f) {
			compound.putInt("Fade", (int) this.fade);
		}
		if (this.tick != 0) {
			compound.putInt("Tick", this.tick);
		}
		return compound;
	}

	public boolean isDefault() {
		return this.clamp && this.reset && this.speed == 1.0f && this.fade == 5.0f && this.tick == 0;
	}

	public /* synthetic */ Object clone() {
		return this.copy();
	}
}
