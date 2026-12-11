package net.syrupstudios.syruplibrary.api.internal;

import net.syrupstudios.syruplibrary.api.client.SyrupClientPlayer;
import net.syrupstudios.syruplibrary.api.client.SyrupHudElement;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.ServiceLoader;

/** Connects the client API to the installed library build. Not for use by plugins. */
public interface SyrupClientBridge {
    static Optional<SyrupClientBridge> find() { return Holder.INSTANCE; }

    Optional<SyrupClientPlayer> player();

    double glintStrength();

    double glintSpeed();

    boolean resourceExists(String id);

    Optional<InputStream> openResource(String id) throws IOException;

    boolean replaceArmorBar(String modId, SyrupHudElement element);

    final class Holder {
        private static final Optional<SyrupClientBridge> INSTANCE = ServiceLoader.load(SyrupClientBridge.class,
                SyrupClientBridge.class.getClassLoader()).findFirst();

        private Holder() {}
    }
}
