package mchorse.emoticons.client;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class ResourceLocation {
    private static final Map<String, Integer> textures = new HashMap<>();
    private final String domain;
    private final String path;

    public ResourceLocation(String name) {
        this(name.contains(":") ? name.substring(0, name.indexOf(':')) : "minecraft", name.substring(name.indexOf(':') + 1));
    }

    public ResourceLocation(String domain, String path) {
        this.domain = domain;
        this.path = path;
    }

    public ResourceLocation(BufferedImage image) {
        this("emoticons", "fixed_skin");
        textures.put(toString(), Minecraft.getMinecraft().renderEngine.allocateAndSetupTexture(image));
    }

    public String getResourceDomain() {
        return domain;
    }

    public String getResourcePath() {
        return path;
    }

    public String toString() {
        return domain + ":" + path;
    }

    public void bind() {
        Integer id = textures.get(toString());
        if (id == null) {
            String file = domain.equals("minecraft") ? "/" + path : "/assets/" + domain + "/" + path;
            id = Minecraft.getMinecraft().renderEngine.getTexture(file);
            textures.put(toString(), id);
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
    }

    public boolean equals(Object other) {
        return other instanceof ResourceLocation && toString().equals(other.toString());
    }

    public int hashCode() {
        return toString().hashCode();
    }
}
