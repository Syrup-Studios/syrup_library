package net.syrupstudios.syruplibrary.api.client;

import net.syrupstudios.syruplibrary.api.internal.SyrupClientBridge;

import java.util.Optional;

/** Access to the local player and client options. */
public final class SyrupClient {
    private SyrupClient() {}

    /** Returns true when the installed library build implements the client API. */
    public static boolean isSupported() {
        return SyrupClientBridge.find().isPresent();
    }

    /**
     * Returns the local player, or an empty result if there is no player.
     * Returns the same instance while the underlying player object stays the same.
     */
    public static Optional<SyrupClientPlayer> player() {
        return SyrupClientBridge.find().flatMap(SyrupClientBridge::player);
    }

    /** Returns the glint strength video option, from 0.0 to 1.0. Defaults to 1.0. */
    public static double glintStrength() {
        return SyrupClientBridge.find().map(SyrupClientBridge::glintStrength).orElse(1.0);
    }

    /** Returns the glint speed video option, from 0.0 to 1.0. Defaults to 0.5. */
    public static double glintSpeed() {
        return SyrupClientBridge.find().map(SyrupClientBridge::glintSpeed).orElse(0.5);
    }
}
