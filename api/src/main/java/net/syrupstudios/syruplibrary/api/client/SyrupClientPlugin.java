package net.syrupstudios.syruplibrary.api.client;

/**
 * Client entry point. Register the implementation in
 * {@code META-INF/services/net.syrupstudios.syruplibrary.api.client.SyrupClientPlugin}.
 * The library loads it once on the physical client, after the common plugins.
 */
public interface SyrupClientPlugin {
    /** Initializes the client plugin. */
    void onInitializeClient();
}
