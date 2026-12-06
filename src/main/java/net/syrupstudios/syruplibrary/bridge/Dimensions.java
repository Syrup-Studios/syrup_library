package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Converts between dimension IDs such as {@code minecraft:overworld} and level keys.
 *
 * <p>The IDs come from {@link ResourceKey#toString()} and from the loaded levels. This class names no
 * resource location type, because those types were renamed in some Minecraft versions.
 */
final class Dimensions {
    private static final String DEFAULT_NAMESPACE = "minecraft:";

    private Dimensions() {
    }

    /**
     * Returns the level key of the loaded level with this ID, or null when no such level is loaded.
     * An ID without a {@code :} uses the {@code minecraft} namespace.
     */
    static ResourceKey<Level> key(MinecraftServer server, String id) {
        if (server == null || id == null) return null;
        String normalized = id.indexOf(':') < 0 ? DEFAULT_NAMESPACE + id : id;
        for (ServerLevel level : server.getAllLevels()) {
            ResourceKey<Level> key = level.dimension();
            if (normalized.equals(id(key))) return key;
        }
        return null;
    }

    /** Returns the ID of a level key, for example {@code minecraft:overworld}. */
    static String id(ResourceKey<Level> key) {
        // The key text has the form "ResourceKey[<registry> / <id>]" in every supported version.
        String text = key.toString();
        int split = text.lastIndexOf(" / ");
        return text.substring(split + 3, text.length() - 1);
    }

    /**
     * Parses and validates a namespaced key, defaulting a missing namespace to {@code minecraft}.
     *
     * @return a two-element array {@code {namespace, path}}
     * @throws IllegalArgumentException if {@code key} is null, blank, or has invalid characters
     */
    static String[] parseKeyParts(String key, String paramName) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException(paramName + " must not be null or blank");
        }
        int colon = key.indexOf(':');
        String namespace;
        String path;
        if (colon < 0) {
            namespace = "minecraft";
            path = key;
        } else {
            if (colon == 0 || colon == key.length() - 1 || key.indexOf(':', colon + 1) >= 0) {
                throw new IllegalArgumentException("Invalid " + paramName + ": " + key);
            }
            namespace = key.substring(0, colon);
            path = key.substring(colon + 1);
        }
        if (!isValidNamespace(namespace) || !isValidPath(path)) {
            throw new IllegalArgumentException("Invalid " + paramName + ": " + key);
        }
        return new String[] { namespace, path };
    }

    private static boolean isValidNamespace(String namespace) {
        for (int i = 0; i < namespace.length(); i++) {
            char c = namespace.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.' || c == '-')) {
                return false;
            }
        }
        return !namespace.isEmpty();
    }

    private static boolean isValidPath(String path) {
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.' || c == '/' || c == '-')) {
                return false;
            }
        }
        return !path.isEmpty();
    }
}
