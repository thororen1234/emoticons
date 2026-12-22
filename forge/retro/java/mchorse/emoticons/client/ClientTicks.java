package mchorse.emoticons.client;

import cpw.mods.fml.common.ITickHandler;
import cpw.mods.fml.common.TickType;
import mchorse.emoticons.capabilities.cosmetic.EmoteController;
import mchorse.emoticons.common.emotes.Emote;
import mchorse.emoticons.common.emotes.Emotes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;

import java.util.Arrays;
import java.util.EnumSet;

public class ClientTicks implements ITickHandler {
    private final EntityModelHandler models;
    private final EmoteKeyboardHandler keys = new EmoteKeyboardHandler();

    public ClientTicks(EntityModelHandler models) {
        this.models = models;
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding[] old = mc.gameSettings.keyBindings;
        KeyBinding[] bindings = Arrays.copyOf(old, old.length + 8);
        bindings[old.length] = keys.menu;
        bindings[old.length + 1] = keys.random;
        System.arraycopy(keys.emotes, 0, bindings, old.length + 2, keys.emotes.length);
        mc.gameSettings.keyBindings = bindings;
        mc.gameSettings.loadOptions();
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    public static void receive(int id, String key) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || !key.matches("[a-z0-9_]+(:[a-z0-9_]+)?")) return;
        Entity player = mc.theWorld.getEntityByID(id);
        Emote emote = Emotes.get(key);
        if (player instanceof AbstractClientPlayer && (emote != null || key.equals("stop"))) {
            EmoteController.get((AbstractClientPlayer) player).setEmote(emote, (AbstractClientPlayer) player);
        }
    }

    public static boolean paused() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.isSingleplayer() && mc.currentScreen != null && mc.currentScreen.doesGuiPauseGame() && !mc.getIntegratedServer().getPublic();
    }

    public void tickEnd(EnumSet<TickType> type, Object... data) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null || paused()) return;
        if (mc.currentScreen == null) keys.onKeyInput();
        for (Object player : mc.theWorld.playerEntities) {
            if (player instanceof AbstractClientPlayer) EmoteController.postUpdate((AbstractClientPlayer) player);
        }
        models.updateCamera(mc.thePlayer);
    }

    public void tickStart(EnumSet<TickType> type, Object... data) {}

    public EnumSet<TickType> ticks() {
        return EnumSet.of(TickType.CLIENT);
    }

    public String getLabel() {
        return "emoticons";
    }
}
