package net.syrupstudios.syruplibrary.api.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;

import java.util.Collection;
import java.util.List;

/**
 * Stands for a Minecraft argument type in a command tree. Syrup Library replaces it with the real type when it
 * registers the command. Get values with {@link SyrupArguments}.
 */
public final class SyrupArgumentType<T> implements ArgumentType<T> {
    public enum Kind {
        /** One online player, by name or selector. */
        PLAYER,
        /** One or more online players, by name or selector. */
        PLAYERS,
        UUID,
        /** A dimension ID. */
        DIMENSION,
        /** A position, with support for relative coordinates. */
        POSITION
    }

    private final Kind kind;
    private final List<String> examples;

    SyrupArgumentType(Kind kind, List<String> examples) {
        this.kind = kind;
        this.examples = examples;
    }

    public Kind kind() { return kind; }

    @Override
    public T parse(StringReader reader) {
        throw new UnsupportedOperationException("Syrup Library replaces this argument type on registration");
    }

    @Override
    public Collection<String> getExamples() { return examples; }
}
