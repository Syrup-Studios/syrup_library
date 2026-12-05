package net.syrupstudios.syruplibrary.api.event;

import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;

import java.util.Objects;

/** Fired when a player sends a chat message. */
public final class SyrupChatEvent {
    private final SyrupPlayer player;
    private final String message;
    private boolean cancelled;

    public SyrupChatEvent(SyrupPlayer player, String message) {
        this.player = Objects.requireNonNull(player, "player");
        this.message = Objects.requireNonNull(message, "message");
    }

    public SyrupPlayer player() {
        return player;
    }

    public String message() {
        return message;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
