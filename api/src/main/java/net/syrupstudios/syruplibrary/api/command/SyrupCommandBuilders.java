package net.syrupstudios.syruplibrary.api.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

/** Brigadier builders typed for {@link SyrupCommandSource}. */
public final class SyrupCommandBuilders {
    private SyrupCommandBuilders() {}

    public static LiteralArgumentBuilder<SyrupCommandSource> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static <T> RequiredArgumentBuilder<SyrupCommandSource, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
