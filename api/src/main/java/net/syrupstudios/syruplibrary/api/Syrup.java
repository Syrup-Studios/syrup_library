package net.syrupstudios.syruplibrary.api;

import net.syrupstudios.syruplibrary.api.internal.SyrupBridge;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;

import java.nio.file.Path;
import java.util.Optional;

/** Information about the running game and loader. */
public final class Syrup {
    private Syrup() {}

    /** Returns the lowercase loader ID: {@code fabric}, {@code forge}, or {@code neoforge}. */
    public static String loader() { return SyrupBridge.get().loader(); }

    /** Returns the running Minecraft version, for example {@code 1.21.1}. */
    public static String minecraftVersion() { return SyrupBridge.get().minecraftVersion(); }

    /** Returns whether a mod with the ID is loaded. */
    public static boolean isModLoaded(String modId) { return SyrupBridge.get().isModLoaded(modId); }

    /** Returns the normalized config directory. */
    public static Path configDirectory() { return SyrupBridge.get().configDirectory(); }

    /** Returns the running server, or an empty result when no server is running. */
    public static Optional<SyrupServer> server() { return SyrupBridge.get().server(); }
}
