package net.syrupstudios.syruplibrary.api.internal;

import net.syrupstudios.syruplibrary.api.SyrupPlugin;
import net.syrupstudios.syruplibrary.api.client.SyrupClientPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

/** Loads plugins once. Called by Syrup Library during mod loading. Not for use by plugins. */
public final class SyrupPluginLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("syrup_library");
    private static boolean loaded;
    private static boolean clientLoaded;

    private SyrupPluginLoader() {}

    public static synchronized void loadPlugins() {
        if (loaded) return;
        loaded = true;
        for (SyrupPlugin plugin : ServiceLoader.load(SyrupPlugin.class, SyrupPlugin.class.getClassLoader())) {
            LOGGER.info("Initializing Syrup plugin {}", plugin.getClass().getName());
            plugin.onInitialize();
        }
    }

    /** Loads the client plugins after the common plugins. */
    public static synchronized void loadClientPlugins() {
        if (clientLoaded) return;
        loadPlugins();
        clientLoaded = true;
        for (SyrupClientPlugin plugin : ServiceLoader.load(SyrupClientPlugin.class,
                SyrupClientPlugin.class.getClassLoader())) {
            LOGGER.info("Initializing Syrup client plugin {}", plugin.getClass().getName());
            plugin.onInitializeClient();
        }
    }
}
