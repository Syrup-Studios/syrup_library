package net.syrupstudios.syruplibrary.api;

/**
 * Entrypoint for mods that use only the version-free API.
 *
 * <p>List the implementation in {@code META-INF/services/net.syrupstudios.syruplibrary.api.SyrupPlugin}.
 * Syrup Library loads it on every loader during mod loading, before any server starts.
 */
public interface SyrupPlugin {
    /** Registers commands, events, and configs. Runs once. */
    void onInitialize();
}
