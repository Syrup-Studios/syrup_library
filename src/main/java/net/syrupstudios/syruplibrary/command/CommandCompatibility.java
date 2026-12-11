package net.syrupstudios.syruplibrary.command;

//? if >=26.4 {
/*import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public final class CommandCompatibility {
    private CommandCompatibility() {}

    static Predicate<CommandSourceStack> requirement(Predicate<CommandSourceStack> check) {
        return check instanceof PermissionProviderCheck<?> ? check : Commands.hasPermission(new SourceCheck(check));
    }

    public static PermissionSet withSource(CommandSourceStack source) {
        return new SourcePermissions(source);
    }

    public static PermissionSet forFunctionCompilation(PermissionSet permissions) {
        // Function compilation has permissions but no player or world.
        return withSource(new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                permissions, CommonComponents.EMPTY, null));
    }

    private record SourcePermissions(CommandSourceStack source) implements PermissionSet {
        @Override
        public boolean hasPermission(Permission permission) {
            return source.permissions().hasPermission(permission);
        }
    }

    private record SourceCheck(Predicate<CommandSourceStack> check) implements PermissionCheck {
        @Override
        public boolean check(PermissionSet permissions) {
            return permissions instanceof SourcePermissions context && check.test(context.source());
        }

        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            // The command packet sends a restricted flag. The permission predicate stays on the server.
            throw new UnsupportedOperationException("Syrup command requirements are server-only");
        }
    }

    static RequiredArgumentBuilder<CommandSourceStack, ?> argument(ArgumentCommandNode<CommandSourceStack, ?> node) {
        var builder = Commands.argument(node.getName(), serializableType(node.getType()));
        if (node.getCommand() != null) builder.executes(node.getCommand());
        if (node.getRedirect() != null) {
            builder.forward(node.getRedirect(), node.getRedirectModifier(), node.isFork());
        }
        var suggestions = node.getCustomSuggestions();
        if (suggestions instanceof CustomSuggestion.BrigadierWrapper<?>) {
            builder.suggests(suggestions);
        } else if (suggestions != null) {
            builder.suggests(SuggestionProviders.serverOnly((server, context, output) ->
                    context.getSource().entity() instanceof ServerPlayer player
                            ? suggestions.getSuggestions(forPlayer(context, player), output)
                            : output.buildFuture()));
        }
        return builder;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static CommandContext<CommandSourceStack> forPlayer(CommandContext<?> context, ServerPlayer player) {
        return (CommandContext) ((CommandContext) context).copyFor(player.createCommandSourceStack());
    }

    private static ArgumentType<?> serializableType(ArgumentType<?> type) {
        return switch (type) {
            case StringArgumentType string -> switch (string.getType()) {
                case SINGLE_WORD -> StringArgument.word();
                case QUOTABLE_PHRASE -> StringArgument.string();
                case GREEDY_PHRASE -> StringArgument.greedyString();
            };
            case BoolArgumentType ignored -> BooleanArgument.bool();
            case IntegerArgumentType number -> IntegerArgument.integer(number.getMinimum(), number.getMaximum());
            case LongArgumentType number -> LongArgument.longArg(number.getMinimum(), number.getMaximum());
            case FloatArgumentType number -> FloatArgument.floatArg(number.getMinimum(), number.getMaximum());
            case DoubleArgumentType number -> DoubleArgument.doubleArg(number.getMinimum(), number.getMaximum());
            default -> type;
        };
    }
}
*///?}
