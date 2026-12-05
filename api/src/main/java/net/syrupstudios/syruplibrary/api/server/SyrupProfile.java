package net.syrupstudios.syruplibrary.api.server;

import java.util.UUID;

/**
 * A player profile from the server's profile cache.
 *
 * @param uuid the player UUID
 * @param name the name as the cache stores it
 */
public record SyrupProfile(UUID uuid, String name) {
}
