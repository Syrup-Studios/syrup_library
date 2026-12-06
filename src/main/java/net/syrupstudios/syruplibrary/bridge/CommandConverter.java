package net.syrupstudios.syruplibrary.bridge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.syrupstudios.syruplibrary.api.command.SyrupArgumentType;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Predicate;

/** Converts an API command tree into Brigadier builders for {@link CommandSourceStack}. */
final class CommandConverter {
    /** Converted nodes by their API source node. Redirect targets are looked up here. */
    private final IdentityHashMap<CommandNode<SyrupCommandSource>, CommandNode<CommandSourceStack>> converted =
            new IdentityHashMap<>();

    private CommandConverter() {}

    /** Copies the root command, its requirement, and its subcommands from {@code from} into {@code to}. */
    static void copyInto(LiteralArgumentBuilder<SyrupCommandSource> from,
                         LiteralArgumentBuilder<CommandSourceStack> to) {
        if (from.getRedirect() != null) {
            throw new IllegalArgumentException("A root command cannot redirect");
        }
        Predicate<CommandSourceStack> loaderRequirement = to.getRequirement();
        Predicate<SyrupCommandSource> apiRequirement = from.getRequirement();
        to.requires(source -> loaderRequirement.test(source) && apiRequirement.test(new ApiCommandSource(source)));
        if (from.getCommand() != null) {
            to.executes(wrapCommand(from.getCommand()));
        }
        CommandConverter converter = new CommandConverter();
        for (CommandNode<SyrupCommandSource> child : from.getArguments()) {
            to.then(converter.convert(child));
        }
    }

    /** Returns the API context for a vanilla context. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static CommandContext<SyrupCommandSource> wrap(CommandContext<CommandSourceStack> context) {
        return (CommandContext) ((CommandContext) context).copyFor(new ApiCommandSource(context.getSource()));
    }

    /** Returns the vanilla context for an API context created from this library. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static CommandContext<CommandSourceStack> vanilla(CommandContext<SyrupCommandSource> context) {
        return (CommandContext) ((CommandContext) context).copyFor(vanilla(context.getSource()));
    }

    /** Returns the vanilla source behind a source created from this library. */
    static CommandSourceStack vanilla(SyrupCommandSource source) {
        return ((ApiCommandSource) source).handle();
    }

    private CommandNode<CommandSourceStack> convert(CommandNode<SyrupCommandSource> node) {
        ArgumentBuilder<CommandSourceStack, ?> builder;
        if (node instanceof ArgumentCommandNode<SyrupCommandSource, ?> argument) {
            builder = argumentBuilder(argument);
        } else {
            builder = Commands.literal(node.getName());
        }
        builder.requires(source -> node.getRequirement().test(new ApiCommandSource(source)));
        if (node.getCommand() != null) {
            builder.executes(wrapCommand(node.getCommand()));
        }
        for (CommandNode<SyrupCommandSource> child : node.getChildren()) {
            builder.then(convert(child));
        }
        if (node.getRedirect() != null) {
            CommandNode<CommandSourceStack> target = converted.get(node.getRedirect());
            if (target == null) {
                throw new IllegalArgumentException("Redirect target is not converted yet: " + node.getRedirect().getName());
            }
            builder.forward(target, wrapRedirect(node.getRedirectModifier()), node.isFork());
        }
        CommandNode<CommandSourceStack> result = builder.build();
        converted.put(node, result);
        return result;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> argumentBuilder(
            ArgumentCommandNode<SyrupCommandSource, ?> node) {
        return argument(node.getName(), vanillaType(node.getType()), node.getCustomSuggestions());
    }

    private static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(
            String name, ArgumentType<T> type, SuggestionProvider<SyrupCommandSource> suggestions) {
        RequiredArgumentBuilder<CommandSourceStack, T> builder = RequiredArgumentBuilder.argument(name, type);
        if (suggestions != null) {
            builder.suggests(wrapSuggestions(suggestions));
        }
        return builder;
    }

    /** Maps Syrup argument types to Minecraft argument types. Other types stay as they are. */
    private static ArgumentType<?> vanillaType(ArgumentType<?> type) {
        if (!(type instanceof SyrupArgumentType<?> syrupType)) {
            return type;
        }
        return switch (syrupType.kind()) {
            case PLAYER -> EntityArgument.player();
            case PLAYERS -> EntityArgument.players();
            case UUID -> UuidArgument.uuid();
            case DIMENSION -> DimensionArgument.dimension();
            case POSITION -> Vec3Argument.vec3();
        };
    }

    private static Command<CommandSourceStack> wrapCommand(Command<SyrupCommandSource> command) {
        return context -> command.run(wrap(context));
    }

    private static SuggestionProvider<CommandSourceStack> wrapSuggestions(
            SuggestionProvider<SyrupCommandSource> provider) {
        return (context, builder) -> provider.getSuggestions(wrap(context), builder);
    }

    private static RedirectModifier<CommandSourceStack> wrapRedirect(RedirectModifier<SyrupCommandSource> modifier) {
        if (modifier == null) {
            return null;
        }
        return context -> {
            Collection<SyrupCommandSource> sources = modifier.apply(wrap(context));
            List<CommandSourceStack> result = new ArrayList<>(sources.size());
            for (SyrupCommandSource source : sources) {
                result.add(vanilla(source));
            }
            return result;
        };
    }
}
