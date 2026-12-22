package mchorse.emoticons.client;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class Identifier {
    private static final Map<String, Integer> textures = new HashMap<>();
    private final String namespace;
    private final String path;

    public Identifier(String name) {
        this(name.contains(":") ? name.substring(0, name.indexOf(':')) : "minecraft", name.substring(name.indexOf(':') + 1));
    }

    public Identifier(String namespace, String path) {
        this.namespace = namespace;
        this.path = path;
    }

    public void register(BufferedImage image) {
        textures.put(toString(), Minecraft.getInstance().textureManager.load(image));
    }

    public String getNamespace() { return namespace; }
    public String getPath() { return path; }
    public String toString() { return namespace + ":" + path; }
    public boolean equals(Object other) { return other instanceof Identifier && toString().equals(other.toString()); }
    public int hashCode() { return toString().hashCode(); }

    public void bind() {
        Integer id = textures.get(toString());
        if (id != null) GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        else Minecraft.getInstance().textureManager.bind(namespace.equals("minecraft") ? "/" + path : "/assets/" + namespace + "/" + path);
    }
}
