package net.syrupstudios.syruplibrary.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
//? if >=26.4
//import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Registers loader-aware commands and their permission predicates. */
public final class SyrupCommands {
    private static final List<CommandSpec> COMMANDS = new ArrayList<>();
    private static final Set<String> SUBCOMMAND_PERMISSIONS = new HashSet<>();
    private static final Set<String> ROOT_PERMISSIONS = new HashSet<>();
    private static final Pattern NODE_LITERAL = Pattern.compile("[a-z0-9_-]+");

    private SyrupCommands() {}

    public enum Access {
        EVERYONE,
        GAME_MASTERS
    }

    /** Declares commands during mod initialization. */
    public static final class Registrar {
        private final String modId;
        private final String namespace;
        private final boolean namespaced;
        private final boolean aliases;

        private Registrar(String modId, String namespace, boolean namespaced, boolean aliases) {
            this.modId = modId;
            this.namespace = namespace;
            this.namespaced = namespaced;
            this.aliases = aliases;
        }

        public void command(String name, Access access,
                            Predicate<CommandSourceStack> extraRequirement,
                            Consumer<LiteralArgumentBuilder<CommandSourceStack>> configure) {
            validate(name, "name");
            Objects.requireNonNull(access, "access");
            Objects.requireNonNull(extraRequirement, "extraRequirement");
            Objects.requireNonNull(configure, "configure");
            String permissionNode = "command." + name;
            String permissionKey = modId + "." + permissionNode;
            if (SUBCOMMAND_PERMISSIONS.contains(permissionKey)) {
                throw new IllegalArgumentException("Command permission conflicts with subcommand node: " + permissionKey);
            }
            ROOT_PERMISSIONS.add(permissionKey);
            COMMANDS.add(new CommandSpec(modId, namespace, namespaced, aliases, name,
                    Platform.INSTANCE.commandPermission(modId, permissionNode,
                            access == Access.EVERYONE), extraRequirement, configure));
        }

        public void command(String name, Access access,
                            Consumer<LiteralArgumentBuilder<CommandSourceStack>> configure) {
            command(name, access, source -> true, configure);
        }

        public void everyone(String name,
                             Consumer<LiteralArgumentBuilder<CommandSourceStack>> configure) {
            command(name, Access.EVERYONE, configure);
        }

        public void admin(String name,
                          Consumer<LiteralArgumentBuilder<CommandSourceStack>> configure) {
            command(name, Access.GAME_MASTERS, configure);
        }

        /** Creates a named permission for a literal subcommand path. */
        public Predicate<CommandSourceStack> subcommandPermission(
                String root, String path, Access access,
                Predicate<CommandSourceStack> extraRequirement) {
            validateLiteral(root, "root");
            Objects.requireNonNull(access, "access");
            Objects.requireNonNull(extraRequirement, "extraRequirement");
            String[] segments = Objects.requireNonNull(path, "path").split("\\.", -1);
            for (String segment : segments) validateLiteral(segment, "path segment");
            String node = "command." + root + "." + path;
            String key = modId + "." + node;
            if (ROOT_PERMISSIONS.contains(key)) {
                throw new IllegalArgumentException("Subcommand permission conflicts with command node: " + key);
            }
            if (!SUBCOMMAND_PERMISSIONS.add(key)) {
                throw new IllegalArgumentException("Duplicate command permission node: " + key);
            }
            Predicate<CommandSourceStack> permission = Platform.INSTANCE.commandPermission(
                    modId, node, access == Access.EVERYONE);
            return source -> permission.test(source) && extraRequirement.test(source);
        }

        public Predicate<CommandSourceStack> subcommandPermission(String root, String path, Access access) {
            return subcommandPermission(root, path, access, source -> true);
        }
    }

    /** Declares a command set during mod initialization. */
    public static void register(String modId, Consumer<Registrar> registrarConsumer) {
        register(modId, modId, true, true, registrarConsumer);
    }

    /** Declares a command set during mod initialization. */
    public static void register(String modId, String namespace, boolean namespaced, boolean aliases,
                                Consumer<Registrar> registrarConsumer) {
        validate(modId, "modId");
        validate(namespace, "namespace");
        Objects.requireNonNull(registrarConsumer, "registrarConsumer")
                .accept(new Registrar(modId, namespace, namespaced, aliases));
    }

    /** Builds and registers all commands for the active loader. */
    public static void dispatch(CommandDispatcher<CommandSourceStack> dispatcher) {
        Objects.requireNonNull(dispatcher, "dispatcher");
        for (CommandSpec spec : COMMANDS) {
            if (!spec.namespaced() || spec.aliases()) {
                dispatcher.register(buildCommand(spec, spec.name()));
            }
            if (spec.namespaced()) {
                dispatcher.register(buildCommand(spec, spec.namespace() + ":" + spec.name()));
            }
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildCommand(CommandSpec spec, String name) {
        // Build the library's command tree before adapting it for Minecraft.
        LiteralArgumentBuilder<CommandSourceStack> command = LiteralArgumentBuilder.<CommandSourceStack>literal(name)
                .requires(source -> spec.permission().test(source) && spec.extraRequirement().test(source));
        spec.configure().accept(command);
        // Brigadier fixes a node's requirement when it is built, so the children are rebuilt with path checks.
        // Redirect targets inside this tree are remapped to the rebuilt nodes. Other targets are kept.
        Set<CommandNode<CommandSourceStack>> treeNodes = Collections.newSetFromMap(new IdentityHashMap<>());
        collectNodes(command.getArguments(), treeNodes);
        Map<CommandNode<CommandSourceStack>, CommandNode<CommandSourceStack>> rebuilt = new IdentityHashMap<>();
        LiteralArgumentBuilder<CommandSourceStack> result = LiteralArgumentBuilder.literal(name);
        //? if >=26.4
        //result.requires(CommandCompatibility.requirement(command.getRequirement()));
        //? if <26.4
        result.requires(command.getRequirement());
        if (command.getCommand() != null) result.executes(command.getCommand());
        if (command.getRedirect() != null) {
            result.forward(command.getRedirect(), command.getRedirectModifier(), command.isFork());
        }
        for (CommandNode<CommandSourceStack> child : command.getArguments()) {
            result.then(withPathPermission(spec, child, spec.name(), treeNodes, rebuilt));
        }
        return result;
    }

    private static void collectNodes(Collection<CommandNode<CommandSourceStack>> nodes,
                                     Set<CommandNode<CommandSourceStack>> out) {
        for (CommandNode<CommandSourceStack> node : nodes) {
            out.add(node);
            collectNodes(node.getChildren(), out);
        }
    }

    /**
     * Copies a node and gives each literal child a {@code <modId>.command.<root>.<path>} check. Argument nodes
     * keep their requirement and do not add to the path. When no permission provider sets the node, the
     * original requirement decides. Nodes declared with {@code subcommandPermission} keep that declaration.
     *
     * <p>A redirect to a node in the same tree points to the rebuilt copy. Children are rebuilt before their
     * parent, so a target that is not rebuilt yet is rejected. Redirects to other nodes are kept.
     */
    private static CommandNode<CommandSourceStack> withPathPermission(
            CommandSpec spec, CommandNode<CommandSourceStack> node, String parentPath,
            Set<CommandNode<CommandSourceStack>> treeNodes,
            Map<CommandNode<CommandSourceStack>, CommandNode<CommandSourceStack>> rebuilt) {
        //? if >=26.4 {
        /*ArgumentBuilder<CommandSourceStack, ?> builder =
                node instanceof ArgumentCommandNode<CommandSourceStack, ?> argument
                        ? CommandCompatibility.argument(argument) : node.createBuilder();
        *///?} else
        ArgumentBuilder<CommandSourceStack, ?> builder = node.createBuilder();
        Predicate<CommandSourceStack> requirement = node.getRequirement();
        String path = parentPath;
        if (node instanceof LiteralCommandNode<?> && NODE_LITERAL.matcher(node.getName()).matches()) {
            path = parentPath + "." + node.getName();
            String permissionNode = "command." + path;
            if (!SUBCOMMAND_PERMISSIONS.contains(spec.modId() + "." + permissionNode)) {
                requirement = Platform.INSTANCE.commandPermission(spec.modId(), permissionNode, requirement);
            }
        }
        CommandNode<CommandSourceStack> target = node.getRedirect();
        if (target != null && treeNodes.contains(target)) {
            CommandNode<CommandSourceStack> rebuiltTarget = rebuilt.get(target);
            if (rebuiltTarget == null) {
                throw new IllegalArgumentException("Redirect target '" + target.getName()
                        + "' is in the command tree but is not rebuilt yet");
            }
            builder.forward(rebuiltTarget, node.getRedirectModifier(), node.isFork());
        }
        for (CommandNode<CommandSourceStack> child : node.getChildren()) {
            builder.then(withPathPermission(spec, child, path, treeNodes, rebuilt));
        }
        //? if >=26.4 {
        /*builder.requires(CommandCompatibility.requirement(requirement));
        *///?} else
        builder.requires(requirement);
        CommandNode<CommandSourceStack> built = builder.build();
        rebuilt.put(node, built);
        return built;
    }

    private static void validate(String value, String name) {
        if (Objects.requireNonNull(value, name).isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }

    private static void validateLiteral(String value, String name) {
        if (!Objects.requireNonNull(value, name).matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException(name + " must contain only lowercase letters, digits, _ or -");
        }
    }

    private record CommandSpec(
            String modId,
            String namespace,
            boolean namespaced,
            boolean aliases,
            String name,
            Predicate<CommandSourceStack> permission,
            Predicate<CommandSourceStack> extraRequirement,
            Consumer<LiteralArgumentBuilder<CommandSourceStack>> configure) {}
}
