package mchorse.mclib.utils.resources;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.Identifier;
import java.io.IOException;

public class RLUtils {
	public static Identifier create(String string) {
		if (string.startsWith("blockbuster.actors:")) {
			string = "b.a" + string.substring(18);
		}
		return Identifier.parse(string);
	}

	public static Identifier create(String s, final String s2) {
		if (s.equals("blockbuster.actors")) {
			s = "b.a";
		}
		return Identifier.fromNamespaceAndPath(s, s2);
	}

	public static Identifier create(final Tag element) {
		if (element instanceof ListTag) {
			final ListTag tagList = (ListTag) element;
			if (!tagList.isEmpty()) {
				return create(tagList.getString(0).orElse(""));
			}
		} else if (element instanceof StringTag) {
			return create(((StringTag) element).value());
		}
		return null;
	}

	public static Identifier create(final JsonElement jsonElement) {
		if (jsonElement.isJsonArray()) {
			final JsonArray asJsonArray = jsonElement.getAsJsonArray();
			final int size = asJsonArray.size();
			if (size > 0) {
				final JsonElement value = asJsonArray.get(0);
				if (value.isJsonPrimitive()) {
					return create(value.getAsString());
				}
			}
		} else if (jsonElement.isJsonPrimitive()) {
			return create(jsonElement.getAsString());
		}
		return null;
	}

	public static Tag writeNbt(final Identifier location) {
		if (location != null) {
			return StringTag.valueOf(location.toString());
		}
		return null;
	}

	public static JsonElement writeJson(final Identifier location) {
		if (location != null) {
			return new JsonPrimitive(location.toString());
		}
		return JsonNull.INSTANCE;
	}

	public static Identifier clone(final Identifier location) {
		if (location != null) {
			return create(location.toString());
		}
		return null;
	}

	public static Identifier createActor(final String str, final String str2) {
		if (str.isEmpty()) {
			return null;
		}
		if (str.indexOf(":") == -1) {
			return create("b.a", ((str.indexOf("/") == -1) ? (str2 + "/") : "") + str);
		}
		return create(str);
	}

	public static String getFileName(final Identifier location) {
		if (location == null) {
			return "";
		}
		if (location.getNamespace().equals("b.a")) {
			final String[] split = location.getPath().split("/");
			return split[split.length - 1];
		}
		return location.toString();
	}
}
