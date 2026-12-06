package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.server.MinecraftServer;

/** Holds the running server for the API. Set on server start and cleared on server stop. */
final class ServerHolder {
    private static volatile MinecraftServer server;

    private ServerHolder() {
    }

    static void set(MinecraftServer value) {
        server = value;
    }

    static void clear() {
        server = null;
    }

    /** Returns the running server, or null when no server is running. */
    static MinecraftServer get() {
        return server;
    }
}
