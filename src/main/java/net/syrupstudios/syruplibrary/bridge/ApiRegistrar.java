package net.syrupstudios.syruplibrary.bridge;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandBuilders;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandRegistrar;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;
import net.syrupstudios.syruplibrary.command.SyrupCommands;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Registrar that forwards API commands to the library's {@link SyrupCommands.Registrar}. */
final class ApiRegistrar implements SyrupCommandRegistrar {
    private final SyrupCommands.Registrar handle;

    ApiRegistrar(SyrupCommands.Registrar handle) {
        this.handle = Objects.requireNonNull(handle, "handle");
    }

    @Override
    public void command(String name, Access access, Predicate<SyrupCommandSource> extraRequirement,
                        Consumer<LiteralArgumentBuilder<SyrupCommandSource>> configure) {
        Objects.requireNonNull(extraRequirement, "extraRequirement");
        Objects.requireNonNull(configure, "configure");
        handle.command(name, loaderAccess(access),
                source -> extraRequirement.test(new ApiCommandSource(source)),
                root -> {
                    // A new tree on each call. The library may run this configure step more than once.
                    LiteralArgumentBuilder<SyrupCommandSource> tree = SyrupCommandBuilders.literal(name);
                    configure.accept(tree);
                    CommandConverter.copyInto(tree, root);
                });
    }

    @Override
    public Predicate<SyrupCommandSource> subcommandPermission(String root, String path, Access access,
                                                              Predicate<SyrupCommandSource> extraRequirement) {
        Objects.requireNonNull(extraRequirement, "extraRequirement");
        Predicate<CommandSourceStack> permission = handle.subcommandPermission(root, path, loaderAccess(access),
                source -> extraRequirement.test(new ApiCommandSource(source)));
        return source -> permission.test(CommandConverter.vanilla(source));
    }

    private static SyrupCommands.Access loaderAccess(Access access) {
        return SyrupCommands.Access.valueOf(Objects.requireNonNull(access, "access").name());
    }
}
