package net.syrupstudios.syruplibrary.api.client;

import net.syrupstudios.syruplibrary.api.internal.SyrupClientBridge;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/** Access to resources in the client resource manager. */
public final class SyrupResources {
    private SyrupResources() {}

    /** Returns true if the client has the resource. Use an ID such as {@code namespace:path/with.extension}. */
    public static boolean exists(String id) {
        return SyrupClientBridge.find().map(bridge -> bridge.resourceExists(id)).orElse(false);
    }

    /** Opens the resource if present. The caller closes the stream. */
    public static Optional<InputStream> open(String id) throws IOException {
        var bridge = SyrupClientBridge.find();
        if (bridge.isEmpty()) return Optional.empty();
        return bridge.get().openResource(id);
    }
}
