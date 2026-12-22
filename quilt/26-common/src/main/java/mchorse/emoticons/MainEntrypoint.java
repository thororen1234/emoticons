package mchorse.emoticons;

import mchorse.emoticons.network.EmoteCatalog;
import net.fabricmc.api.ModInitializer;

public class MainEntrypoint implements ModInitializer {
    public void onInitialize() {
        EmoteCatalog.loadCustom();
    }
}
