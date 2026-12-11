---
title: Commands
description: Declare commands with loader-aware permissions.
---

# Commands

Use `SyrupCommands` to declare commands during mod initialization. The helper registers them with the active loader.

```java
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.syrupstudios.syruplibrary.command.SyrupCommands;

SyrupCommands.register("my_mod", commands -> {
    var homeSetPermission = commands.subcommandPermission(
            "home", "set", SyrupCommands.Access.GAME_MASTERS);
    commands.everyone("home", command -> command
            .then(LiteralArgumentBuilder.<CommandSourceStack>literal("set")
                    .requires(homeSetPermission)
                    .executes(context -> 1)));
    commands.admin("reload", command -> command.executes(context -> 1));
});
```

Use Brigadier builders in the registration callback. Syrup Library converts the tree to the format Minecraft expects before it registers the commands.

`everyone` uses the loader's default permission for all users. `admin` requires game-master permission by default. `command(name, access, extraRequirement, configure)` supports an additional source predicate.

Every literal subcommand gets a permission node automatically. See [Permission nodes](#permission-nodes). Use `subcommandPermission(root, path, access)` only to give a subcommand a different default access.

Call `subcommandPermission(root, path, access)` directly in the registration callback during initialization, then capture its result and pass it to the subcommand builder's `.requires(...)`. Do not call it inside the `configure` callback; that callback runs later when the command tree is built. The method also has an overload with an `extraRequirement` predicate. The root is one literal name. The path uses dot-separated literal names, such as `"set"` or `"config.set"`. Each node uses `<modId>.command.<root>.<path>`. Nodes are registered when this method is called, before Forge and NeoForge gather permission nodes. Duplicate nodes and collisions with declared root command nodes throw `IllegalArgumentException`.

Brigadier checks the root requirement while traversing to a child. A child permission is independent, but it cannot grant access when the root requirement denies access. Both short aliases and namespaced commands use the same root and child requirements.

The short overload uses the mod ID as the command namespace and enables both short and namespaced forms. A command named `home` is available as `/home` and `/my_mod:home`. The full overload lets you set the mod ID, namespace, whether to register namespaced commands, and whether to register the short alias. When namespaced commands are disabled, the short form is registered. When they are enabled, the namespaced form is always registered; the short form is registered only when aliases are enabled.

Declare commands and subcommand permissions once during initialization. The library retains declarations for dispatch when the loader registers its command tree.

## Permission nodes

Each command declared through `SyrupCommands` has these nodes:

| Node | Created by | Default when no permission mod sets it |
|---|---|---|
| `<modId>.command.<name>` | The root command declaration | `EVERYONE` allows all users. `GAME_MASTERS` requires vanilla game-master permission. |
| `<modId>.command.<name>.<path>` | `subcommandPermission(root, path, access)` | The same rule as the root, using the given access. |
| `<modId>.command.<name>.<path>` | Automatically, for every other literal subcommand | The subcommand's own `.requires(...)` result. Without one, the subcommand is allowed. |

The path joins the literal names from the root to the subcommand with dots. For example, `/home set` in `my_mod` uses `my_mod.command.home.set`. Argument nodes keep their own requirement and are left out of the path, so `/home set <name> confirm` uses `my_mod.command.home.set.confirm`. Literals with characters other than lowercase letters, digits, `_` or `-` do not get a node. They keep their own requirement. A redirecting node keeps its own path check. Brigadier does not check the redirect target's own requirement. The target's children keep their checks. A redirect to a node outside the tree keeps its target. A redirect to a node in the tree that is not built yet makes the command fail with `IllegalArgumentException` when it is registered.

A permission mod can set a node to allow or deny. When it sets nothing, the default in the table applies. A denied root hides all of its subcommands, whatever their nodes say.

Each loader reads the nodes from a different source:

- **Fabric up to 1.21.11:** the Fabric Permissions API (`fabric-permissions-api-v0`). Syrup Library does not bundle it. Permission mods such as LuckPerms ship it. Without it, the defaults apply.
- **Fabric 26.1.2 and later:** Fabric API's permission API (`fabric-permission-api-v1`). Node keys use the form `<modId>:command.<path>`.
- **Forge and NeoForge:** the loader's permission API. Syrup Library registers each node as a boolean node, so permission handlers such as LuckPerms list them.
