package net.syrupstudios.syruplibrary.api.internal;

import net.syrupstudios.syruplibrary.api.SyrupPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

/** Loads plugins once. Called by Syrup Library during mod loading. Not for use by plugins. */
public final class SyrupPluginLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("syrup_library");
    private static boolean loaded;

    private SyrupPluginLoader() {}

    public static synchronized void loadPlugins() {
        if (loaded) return;
        loaded = true;
        for (SyrupPlugin plugin : ServiceLoader.load(SyrupPlugin.class, SyrupPlugin.class.getClassLoader())) {
            LOGGER.info("Initializing Syrup plugin {}", plugin.getClass().getName());
            plugin.onInitialize();
        }
    }
}
