package net.syrupstudios.syruplibrary.api.event;

import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;

import java.util.Objects;

/** Fired before a command is executed. */
public final class SyrupCommandEvent {
    private final SyrupCommandSource source;
    private final String command;
    private boolean cancelled;

    public SyrupCommandEvent(SyrupCommandSource source, String command) {
        this.source = Objects.requireNonNull(source, "source");
        this.command = Objects.requireNonNull(command, "command");
    }

    public SyrupCommandSource source() {
        return source;
    }

    public String command() {
        return command;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
