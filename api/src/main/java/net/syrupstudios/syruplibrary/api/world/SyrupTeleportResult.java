package net.syrupstudios.syruplibrary.api.world;

/** The result of a player teleport. */
public enum SyrupTeleportResult {
    SUCCESS,
    /** The player is not online. */
    PLAYER_OFFLINE,
    /** The position is not finite, outside the world limits, or not spawnable. */
    INVALID_DESTINATION,
    /** The dimension does not exist on this server. */
    UNKNOWN_DIMENSION,
    /** The game did not move the player to the exact location. */
    REJECTED
}
