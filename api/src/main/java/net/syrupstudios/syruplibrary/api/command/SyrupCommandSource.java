package net.syrupstudios.syruplibrary.api.command;

import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

import java.util.Optional;

/** The sender of a command: a player, the console, a command block, or another source. */
public interface SyrupCommandSource {
    /** Returns the player that runs the command, or an empty result for other sources. */
    Optional<SyrupPlayer> player();

    SyrupServer server();

    /** Returns the source name, for example the player name or {@code Server}. */
    String name();

    /** Returns the position and rotation that the command runs at. */
    SyrupLocation location();

    /** Returns whether the source has vanilla game-master permission (level 2). */
    boolean isOperator();

    /**
     * Returns whether this source has the given permission node, using {@code fallback} when no
     * permission provider overrides it.
     *
     * <p>On Forge and NeoForge, nodes created after server permission gathering use the fallback
     * check.
     */
    boolean hasPermission(String node, SyrupCommandRegistrar.Access fallback);

    /** Sends feedback. When {@code broadcastToOperators} is true, operators also see it. */
    void sendSuccess(Component message, boolean broadcastToOperators);

    void sendFailure(Component message);
}
