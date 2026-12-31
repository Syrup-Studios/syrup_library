package net.syrupstudios.syruplibrary.api.server;

import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import net.syrupstudios.syruplibrary.api.world.SyrupWorldBorder;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** The running server. Call methods on the server thread unless a method says otherwise. */
public interface SyrupServer {
    List<SyrupPlayer> onlinePlayers();

    Optional<SyrupPlayer> player(UUID uuid);

    /** Finds an online player by name, ignoring case. */
    Optional<SyrupPlayer> player(String name);

    /** Returns a handle for a player who may be offline. */
    SyrupPlayer offlinePlayer(UUID uuid, String name);

    /** Looks up a player UUID by name in the server's profile cache. */
    Optional<UUID> cachedPlayerId(String name);

    /** Looks up a player name by UUID in the server's profile cache. */
    Optional<String> cachedPlayerName(UUID uuid);

    /** Looks up a player profile by name in the server's profile cache. The name is the one the cache stores. */
    Optional<SyrupProfile> cachedProfile(String name);

    /** Returns whether the world has saved player data for the UUID. */
    boolean hasPlayerData(UUID uuid);

    /** Returns the root directory of the world save. */
    Path worldDirectory();

    String levelName();

    /** Returns the center of the world spawn block in the overworld, with no rotation. */
    SyrupLocation spawnLocation();

    /** Returns the center and bounds of the dimension's world border, or empty if the dimension is not loaded. */
    Optional<SyrupWorldBorder> worldBorder(String dimension);

    /**
     * Searches for a safe, non-fluid landing location in {@code dimension} within
     * {@code [minDistance, maxDistance]} blocks of {@code (centerX, centerZ)}, clamped to the world border.
     * The destination needs ground support at foot level and space for a standing player.
     * Returns empty if the dimension is not loaded or no safe spot is found within {@code maxAttempts}.
     *
     * @throws IllegalArgumentException if {@code dimension} is null or blank, {@code centerX} or {@code centerZ}
     *         is not finite, {@code minDistance < 0}, {@code maxDistance < minDistance}, {@code maxAttempts <= 0},
     *         or {@code yaw} or {@code pitch} is not finite
     */
    Optional<SyrupLocation> findSafeRandomLocation(
            String dimension,
            double centerX,
            double centerZ,
            int minDistance,
            int maxDistance,
            int maxAttempts,
            boolean avoidOceans,
            float yaw,
            float pitch
    );

    void broadcast(Component message);

    /** Returns whether the current thread is the server thread. Safe on any thread. */
    boolean isServerThread();

    /** Runs the task on the server thread. Safe on any thread. */
    void execute(Runnable task);

    /** Decodes an item tag and returns its display hover name, or empty if the tag is not a valid item. */
    Optional<Component> itemDisplayName(SyrupCompound itemTag);

    /** Sends the current command tree to all online players. */
    void resendCommands();

    /**
     * Reads a {@code minecraft:custom} stat value for every online player and every offline player stats file.
     * Keys without a namespace default to {@code minecraft:}.
     *
     * @throws IllegalArgumentException if {@code customStatId} is null, blank, or not a valid namespaced key
     */
    Map<UUID, Integer> readCustomStats(String customStatId);
}
