package mchorse.emoticons.client;

import mchorse.emoticons.client.gui.GuiEmotes;

import java.util.ArrayList;
import java.util.List;

import mchorse.emoticons.ClientProxy;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.capabilities.cosmetic.ICosmetic;

import mchorse.emoticons.common.EmoteAPI;
import mchorse.emoticons.common.emotes.Emote;
import mchorse.emoticons.common.emotes.Emotes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.glfw.GLFW;

public class KeyboardHandler {
	public static KeyMapping random;
	public static KeyMapping emote1;
	public static KeyMapping emote2;
	public static KeyMapping emote3;
	public static KeyMapping emote4;
	public static KeyMapping emote5;
	public static KeyMapping emote6;
	public static KeyMapping emotes;
	public static KeyMapping stopEmote;
	public static KeyMapping reloadEmotes;

	public static void init() {
		String pre = "emoticons.keys.";
		KeyMapping.Category category = KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("emoticons", "emotes"));

		int KEY_O = GLFW.GLFW_KEY_O;
		int KEY_NUMPAD1 = GLFW.GLFW_KEY_KP_1;
		int KEY_NUMPAD2 = GLFW.GLFW_KEY_KP_2;
		int KEY_NUMPAD3 = GLFW.GLFW_KEY_KP_3;
		int KEY_NUMPAD4 = GLFW.GLFW_KEY_KP_4;
		int KEY_NUMPAD5 = GLFW.GLFW_KEY_KP_5;
		int KEY_NUMPAD6 = GLFW.GLFW_KEY_KP_6;
		int KEY_M = GLFW.GLFW_KEY_M;
		int KEY_NONE = GLFW.GLFW_KEY_UNKNOWN;

		random = new KeyMapping(pre + "random", KEY_O, category);
		emote1 = new KeyMapping(pre + "emote1", KEY_NUMPAD1, category);
		emote2 = new KeyMapping(pre + "emote2", KEY_NUMPAD2, category);
		emote3 = new KeyMapping(pre + "emote3", KEY_NUMPAD3, category);
		emote4 = new KeyMapping(pre + "emote4", KEY_NUMPAD4, category);
		emote5 = new KeyMapping(pre + "emote5", KEY_NUMPAD5, category);
		emote6 = new KeyMapping(pre + "emote6", KEY_NUMPAD6, category);
		emotes = new KeyMapping(pre + "emotes", KEY_M, category);
		stopEmote = new KeyMapping(pre + "stop_emote", KEY_NONE, category);
		reloadEmotes = new KeyMapping(pre + "reload_emotes", KEY_NONE, category);

		random = KeyMappingHelper.registerKeyMapping(random);
		emote1 = KeyMappingHelper.registerKeyMapping(emote1);
		emote2 = KeyMappingHelper.registerKeyMapping(emote2);
		emote3 = KeyMappingHelper.registerKeyMapping(emote3);
		emote4 = KeyMappingHelper.registerKeyMapping(emote4);
		emote5 = KeyMappingHelper.registerKeyMapping(emote5);
		emote6 = KeyMappingHelper.registerKeyMapping(emote6);
		emotes = KeyMappingHelper.registerKeyMapping(emotes);
		stopEmote = KeyMappingHelper.registerKeyMapping(stopEmote);
		reloadEmotes = KeyMappingHelper.registerKeyMapping(reloadEmotes);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null && client.screen == null && !client.isPaused()) {
				onKeyPress(client.player);
			}
		});
	}

	private static void onKeyPress(Player player) {
		ICosmetic cap = EmoteController.get(player);

		if (cap != null) {
			processKeybind(player, cap);
		}
	}

	private static void processKeybind(Player player, ICosmetic cap) {
		Emote emote = cap.getEmote();
		String key = null;
		EmoteKeys emotesObj = ClientProxy.keys;

		if (random.consumeClick()) {
			List<String> keys = new ArrayList<>();
			keys.addAll(Emotes.EMOTES.keySet());
			if (!keys.isEmpty()) {
				key = keys.get((int) (keys.size() * Math.random()));
			}
		}

		if (emotesObj != null && emotesObj.emotes.size() >= 6) {
			if (emote1.consumeClick())
				key = emotesObj.emotes.get(0);
			if (emote2.consumeClick())
				key = emotesObj.emotes.get(1);
			if (emote3.consumeClick())
				key = emotesObj.emotes.get(2);
			if (emote4.consumeClick())
				key = emotesObj.emotes.get(3);
			if (emote5.consumeClick())
				key = emotesObj.emotes.get(4);
			if (emote6.consumeClick())
				key = emotesObj.emotes.get(5);
		}

		double dist = Math.abs(player.getDeltaMovement().x) + Math.abs(player.getDeltaMovement().z);

		if (player.onGround() && dist < 0.05 && key != null && !key.isEmpty()) {
			EmoteAPI.setEmoteClient(key, player);
		}

		if (stopEmote.consumeClick() && emote != null) {
			EmoteAPI.setEmoteClient("", player);
		}

		if (emotes.consumeClick()) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.screen == null) {
				try {
					mc.setScreen(new GuiEmotes());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		if (reloadEmotes.consumeClick()) {
			mchorse.emoticons.ClientConfig.load();
			ClientProxy.reloadActions();
		}
	}
}
