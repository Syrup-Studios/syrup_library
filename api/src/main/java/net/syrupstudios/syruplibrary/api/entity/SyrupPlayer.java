package net.syrupstudios.syruplibrary.api.entity;

import net.syrupstudios.syruplibrary.api.inventory.SyrupHatResult;
import net.syrupstudios.syruplibrary.api.inventory.SyrupWorkstation;
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import net.syrupstudios.syruplibrary.api.world.SyrupTeleportResult;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;

/**
 * A handle to a player by UUID. It stays valid after respawns and dimension changes.
 *
 * <p>Methods that read or change the player throw {@link IllegalStateException} when the player is offline,
 * except {@link #sendMessage} and {@link #sendActionBar}, which do nothing then, and {@link #teleport}, which
 * returns {@link SyrupTeleportResult#PLAYER_OFFLINE}. Call them on the server thread.
 */
public interface SyrupPlayer {
    UUID uuid();

    /** Returns the profile name. */
    String name();

    /**
     * Returns true when the player is in the player list, is not removed, and has not disconnected.
     * The other state methods use the same check.
     */
    boolean isOnline();

    SyrupServer server();

    /** Returns the display name as plain text with no formatting. */
    Component displayName();

    /** Broadcasts an updated display name for this player to all online players. */
    void refreshDisplayName();

    SyrupLocation location();

    float health();

    float maxHealth();

    void setHealth(float health);

    void setFoodLevel(int foodLevel);

    void setSaturation(float saturation);

    void clearFire();

    boolean canFly();

    void setCanFly(boolean canFly);

    boolean isFlying();

    void setFlying(boolean flying);

    boolean isInvulnerable();

    void setInvulnerable(boolean invulnerable);

    boolean isCreativeOrSpectator();

    /** Returns true when the player is in spectator game mode. */
    boolean isSpectator();

    /**
     * Returns the percentage speed boost for the given attribute modifier key, {@code 0.0} when absent,
     * or empty when the player has no movement speed attribute.
     *
     * <p>{@code legacyUuid} is optional and used on UUID-based Minecraft versions below 1.21 so existing
     * saved modifiers remain compatible.
     *
     * @throws IllegalArgumentException if {@code modifierKey} is null, blank, or not a valid key
     */
    OptionalDouble speedBoostPercent(String modifierKey, UUID legacyUuid);

    /**
     * Returns the percentage speed boost for the given attribute modifier key, {@code 0.0} when absent,
     * or empty when the player has no movement speed attribute.
     *
     * @throws IllegalArgumentException if {@code modifierKey} is null, blank, or not a valid key
     */
    default OptionalDouble speedBoostPercent(String modifierKey) {
        return speedBoostPercent(modifierKey, null);
    }

    /**
     * Sets or removes a permanent multiplicative movement speed modifier for the given key.
     * Passing {@code 0.0} removes any existing modifier with that key.
     *
     * <p>{@code legacyUuid} is optional and used on UUID-based Minecraft versions below 1.21 so existing
     * saved modifiers remain compatible.
     *
     * @return {@code true} if the modifier was updated, or {@code false} if the player has no movement speed attribute
     * @throws IllegalArgumentException if {@code modifierKey} is null, blank, or not a valid key, or if {@code percent} is not finite
     */
    boolean setSpeedBoostPercent(String modifierKey, UUID legacyUuid, double percent);

    /**
     * Sets or removes a permanent multiplicative movement speed modifier for the given key.
     * Passing {@code 0.0} removes any existing modifier with that key.
     *
     * @return {@code true} if the modifier was updated, or {@code false} if the player has no movement speed attribute
     * @throws IllegalArgumentException if {@code modifierKey} is null, blank, or not a valid key, or if {@code percent} is not finite
     */
    default boolean setSpeedBoostPercent(String modifierKey, double percent) {
        return setSpeedBoostPercent(modifierKey, null, percent);
    }

    /** Returns true when the player has not died. */
    boolean isAlive();

    /** Returns true while the player has a recent hurt timer, which is set after the player takes damage. */
    boolean isRecentlyHurt();

    void sendMessage(Component message);

    void sendActionBar(Component message);

    /**
     * Raycasts from the player's eye position along the look vector up to {@code maxDistance}.
     * Returns empty when no block is hit, or the top-of-column landing position keeping the player's
     * dimension, yaw, and pitch.
     *
     * @throws IllegalArgumentException if {@code maxDistance} is not finite or not positive
     * @throws IllegalStateException if the player is offline
     */
    Optional<SyrupLocation> raycastTopBlock(double maxDistance);

    /**
     * Moves the player to the location, across dimensions if needed. Call it on the server thread.
     *
     * @throws IllegalStateException if it is called off the server thread
     */
    SyrupTeleportResult teleport(SyrupLocation location);

    /** Opens a virtual workstation menu for this player. */
    void openWorkstation(SyrupWorkstation workstation, Component title);

    /** Opens a 27-slot trashcan menu whose contents are discarded when closed. */
    void openTrashcan(Component title);

    /** Opens an ender chest menu backed by {@code owner}'s ender chest inventory. */
    void openEnderChest(SyrupPlayer owner, Component title);

    /** Opens a 45-slot inventory view of {@code target}'s armor, offhand, and main inventory. */
    void openInventoryView(SyrupPlayer target, Component title);

    /** Serializes non-empty items from the hotbar (slots 0..8) or the full inventory. */
    List<SyrupCompound> captureInventoryItems(boolean hotbarOnly);

    /**
     * Gives serialized items to this player, optionally dropping excess items when the inventory is full.
     *
     * @return the number of input stacks with at least one item added to the inventory or
     *         dropped. A partial stack counts once, even if it is both added and dropped.
     */
    int giveItems(List<SyrupCompound> items, boolean dropExcess);

    /** Equips one item from the player's main hand onto the head slot. */
    SyrupHatResult equipMainHandAsHat();

    /** Disconnects this online player with the given reason. */
    void disconnect(Component reason);
}
