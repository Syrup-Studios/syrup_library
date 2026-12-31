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

Call `subcommandPermission(root, path, access)` in the registration callback during initialization.
Pass the returned predicate to the subcommand builder's `.requires(...)`.
The `configure` callback runs later, when the loader builds the command tree.
Use the overload with `extraRequirement` to add a source predicate.

The root is one literal name. Use dot-separated literal names for the path, such as `"set"` or `"config.set"`.
The node key is `<modId>.command.<root>.<path>`.
Syrup Library registers the node when you call the method, before Forge and NeoForge collect permission nodes.
Duplicate nodes and collisions with root command nodes throw `IllegalArgumentException`.

Brigadier checks the root permission before it checks the child permission.
Both short aliases and namespaced commands use the same permission checks.

The short overload uses the mod ID as the namespace and registers both forms.
For example, it registers `/home` and `/my_mod:home`.

The full overload lets you set the mod ID, the namespace, and which forms to register.
With namespaces disabled, it registers the short form.
With namespaces enabled, it registers the namespaced form and adds the short form only if aliases are enabled.

Declare commands and subcommand permissions once during initialization. The library retains declarations for dispatch when the loader registers its command tree.

## Permission nodes

Each command declared through `SyrupCommands` has these nodes.

| Node | Created by | Default when no permission mod sets it |
|---|---|---|
| `<modId>.command.<name>` | The root command declaration | `EVERYONE` allows all users. `GAME_MASTERS` requires vanilla game-master permission. |
| `<modId>.command.<name>.<path>` | `subcommandPermission(root, path, access)` | The same rule as the root, using the given access. |
| `<modId>.command.<name>.<path>` | Automatically, for every other literal subcommand | The subcommand's own `.requires(...)` result. Without one, the subcommand is allowed. |

The path joins the literal names from the root to the subcommand with dots. For example, `/home set` in `my_mod` uses `my_mod.command.home.set`.
Argument nodes keep their own requirement. Omit them from the permission path. For example, `/home set <name> confirm` uses `my_mod.command.home.set.confirm`.
Literals with characters outside lowercase letters, digits, `_`, and `-` keep their own requirement.

A redirecting node keeps its path check. Brigadier checks the target's children when it traverses them and skips the target's own requirement.
Redirects to nodes outside the tree keep their targets. A redirect to a node in the tree that has yet to be built throws `IllegalArgumentException` during registration.

A permission mod can set a node to allow or deny. When it sets nothing, the default in the table applies. A denied root hides all of its subcommands, whatever their nodes say.

On all Fabric targets, Syrup Library uses the optional Fabric Permissions API (`fabric-permissions-api-v0`) with the dot-separated keys above.
Permission mods such as LuckPerms can supply the API. Without it, the defaults apply.

On Forge and NeoForge, Syrup Library registers each node as a boolean node with the loader's permission API.
Permission handlers such as LuckPerms can list these nodes.
