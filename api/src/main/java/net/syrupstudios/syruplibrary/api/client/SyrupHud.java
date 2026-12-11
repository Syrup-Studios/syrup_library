package net.syrupstudios.syruplibrary.api.client;

import net.syrupstudios.syruplibrary.api.internal.SyrupClientBridge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/** Access to the client HUD. */
public final class SyrupHud {
    private static final Logger LOGGER = LoggerFactory.getLogger("syrup_library");
    private static String armorBarOwner;

    private SyrupHud() {}

    /**
     * Replaces the vanilla armor row and the Overflowing Bars armor row when that mod is loaded.
     * Returns false if the client API is unavailable or the armor row already has a replacement.
     */
    public static synchronized boolean replaceArmorBar(String modId, SyrupHudElement element) {
        if (armorBarOwner != null) {
            LOGGER.warn("Cannot replace the armor bar for {}. {} already registered a replacement.",
                    modId, armorBarOwner);
            return false;
        }

        var bridge = SyrupClientBridge.find();
        if (bridge.isEmpty()) return false;
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(element, "element");
        if (!bridge.get().replaceArmorBar(modId, element)) return false;
        armorBarOwner = modId;
        return true;
    }
}
