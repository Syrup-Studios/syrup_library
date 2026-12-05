package net.syrupstudios.syruplibrary.api.event;

import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;

import java.util.function.Consumer;

/** Server and player events. All events run on the server thread. */
public final class SyrupEvents {
    /** After the server has started and loaded its worlds. */
    public static final SyrupEvent<Consumer<SyrupServer>> SERVER_STARTED = new SyrupEvent<>("server started");
    /** When the server starts to stop, while players and worlds are still available. */
    public static final SyrupEvent<Consumer<SyrupServer>> SERVER_STOPPING = new SyrupEvent<>("server stopping");
    /** At the start of each server tick. */
    public static final SyrupEvent<Consumer<SyrupServer>> SERVER_TICK = new SyrupEvent<>("server tick");
    /** After a player has joined. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_JOIN = new SyrupEvent<>("player join");
    /** When a player leaves, while the player is still online. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_LEAVE = new SyrupEvent<>("player leave");
    /** After a player has died, at the location of death. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_DEATH = new SyrupEvent<>("player death");
    /** After a player has respawned. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_RESPAWN = new SyrupEvent<>("player respawn");
    /** After a player's game mode has changed. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_GAME_MODE_CHANGE = new SyrupEvent<>("player game mode change");
    /** When a player sends a chat message. */
    public static final SyrupEvent<Consumer<SyrupChatEvent>> PLAYER_CHAT = new SyrupEvent<>("player chat");
    /** Before a command is executed. */
    public static final SyrupEvent<Consumer<SyrupCommandEvent>> COMMAND_EXECUTE = new SyrupEvent<>("command execute");
    /** When a player's display name or tab list name is resolved. */
    public static final SyrupEvent<Consumer<SyrupDisplayNameEvent>> PLAYER_DISPLAY_NAME = new SyrupEvent<>("player display name");
    /** Before a player is moved by the vanilla teleport command. */
    public static final SyrupEvent<Consumer<SyrupPlayer>> PLAYER_VANILLA_TELEPORT = new SyrupEvent<>("player vanilla teleport");

    private SyrupEvents() {}
}
