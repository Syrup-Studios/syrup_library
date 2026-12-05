package net.syrupstudios.syruplibrary.api.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.syrupstudios.syruplibrary.api.internal.SyrupBridge;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Declares commands with permission nodes. It works like the library's version-specific
 * {@code SyrupCommands}, but command trees use {@link SyrupCommandSource}.
 *
 * <p>Build trees with {@link SyrupCommandBuilders}. For Minecraft argument types, use {@link SyrupArguments}.
 *
 * <p>Requirements receive a {@link SyrupCommandSource}. The context passed to commands, suggestions,
 * and redirect modifiers carries a {@link SyrupCommandSource}. Child contexts from {@code getChild()} keep the game's own source type.
 * Do not cast them to {@link SyrupCommandSource}.
 */
public interface SyrupCommandRegistrar {
    enum Access {
        EVERYONE,
        GAME_MASTERS
    }

    /** Declares commands during initialization. Commands use the mod ID as namespace, with short aliases. */
    static void register(String modId, Consumer<SyrupCommandRegistrar> registrar) {
        register(modId, modId, true, true, registrar);
    }

    /** Declares commands during initialization. The rules match the version-specific {@code SyrupCommands}. */
    static void register(String modId, String namespace, boolean namespaced, boolean aliases,
                         Consumer<SyrupCommandRegistrar> registrar) {
        SyrupBridge.get().registerCommands(modId, namespace, namespaced, aliases, registrar);
    }

    void command(String name, Access access, Predicate<SyrupCommandSource> extraRequirement,
                 Consumer<LiteralArgumentBuilder<SyrupCommandSource>> configure);

    default void command(String name, Access access, Consumer<LiteralArgumentBuilder<SyrupCommandSource>> configure) {
        command(name, access, source -> true, configure);
    }

    default void everyone(String name, Consumer<LiteralArgumentBuilder<SyrupCommandSource>> configure) {
        command(name, Access.EVERYONE, configure);
    }

    default void admin(String name, Consumer<LiteralArgumentBuilder<SyrupCommandSource>> configure) {
        command(name, Access.GAME_MASTERS, configure);
    }

    /** Creates a named permission with its own default for a literal subcommand path. */
    Predicate<SyrupCommandSource> subcommandPermission(String root, String path, Access access,
                                                       Predicate<SyrupCommandSource> extraRequirement);

    default Predicate<SyrupCommandSource> subcommandPermission(String root, String path, Access access) {
        return subcommandPermission(root, path, access, source -> true);
    }
}
