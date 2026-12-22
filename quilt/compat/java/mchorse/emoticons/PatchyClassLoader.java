package mchorse.emoticons;

import java.net.URL;
import java.net.URLClassLoader;

public final class PatchyClassLoader extends URLClassLoader {
	public PatchyClassLoader(URL jar, ClassLoader parent) {
		super(new URL[] { jar }, parent);
	}

	@Override
	protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
		if (!name.startsWith("com.mojang.patchy.")) return super.loadClass(name, resolve);
		synchronized (getClassLoadingLock(name)) {
			Class<?> type = findLoadedClass(name);
			if (type == null) type = findClass(name);
			if (resolve) resolveClass(type);
			return type;
		}
	}
}
