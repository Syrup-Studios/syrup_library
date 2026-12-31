---
title: Version-free API
description: Build one mod jar that runs on every Minecraft version and loader that Syrup Library supports.
---

# Version-free API

The version-free API is a small Java library. It does not contain Minecraft or loader classes. Syrup Library
implements it for each Minecraft version and loader. A mod that uses only this API can ship one jar for all
supported versions and loaders.

The API has these parts.

- Syrup Library calls plugins when it loads mods.
- Declare commands and argument types.
- Listen for server and player events.
- Read server and player data, change player state, and move players.

Use the API when you want one jar. If your mod needs classes from one Minecraft version, use the versioned
Syrup Library classes instead.

## Dependency

Use `net.syrupstudios:syrup_library-api` as a compile-only dependency.
Users must install Syrup Library with your mod to provide the API classes at runtime.

On Forge and NeoForge, the nested API jar loads as a game library. Its manifest sets `FMLModType: GAMELIBRARY`.
This lets the API find the library and plugin services in the game layer.

```kotlin
repositories {
    maven("https://maven.syrupstudios.net/releases/")
}

dependencies {
    compileOnly("net.syrupstudios:syrup_library-api:0.8.1")
}
```

This example uses the repository target version. Set your mod to target Java 17 to support all [supported releases](../../development.md#build-targets).

The API jar includes relocated Adventure classes. The API builds against Brigadier, Gson, SLF4J, and JSON5 Java as compile-only dependencies.

## Plugin entrypoint

Create a class that implements `SyrupPlugin`.

```java
package com.example.mymod;

import net.syrupstudios.syruplibrary.api.SyrupPlugin;

public final class MyModPlugin implements SyrupPlugin {
    @Override
    public void onInitialize() {
        // Register commands, events, and configs here.
    }
}
```

Syrup Library calls `onInitialize` once, during mod loading, before any server starts.

List the plugin class in a service file. The file name is the full name of the interface.

```text
src/main/resources/META-INF/services/net.syrupstudios.syruplibrary.api.SyrupPlugin
```

The file contains one line with the full class name.

```text
com.example.mymod.MyModPlugin
```

Each plugin needs its own line in this file. Syrup Library finds plugins with `ServiceLoader`.

## Mod metadata

A universal jar needs metadata for each loader. Put these files in the jar.

| File | Loader |
|---|---|
| `fabric.mod.json` | Fabric |
| `META-INF/mods.toml` | Forge |
| `META-INF/neoforge.mods.toml` | NeoForge |

Each file must list `syrup_library` as a dependency.

Forge and NeoForge each need an empty class with the `@Mod` annotation. Syrup Library calls your plugin during mod loading.

### Forge

```java
package com.example.mymod.forge;

import net.minecraftforge.fml.common.Mod;

@Mod("my_mod")
public final class MyModForge {
}
```

### NeoForge

```java
package com.example.mymod.neoforge;

import net.neoforged.fml.common.Mod;

@Mod("my_mod")
public final class MyModNeoForge {
}
```

The mod ID in `@Mod` must match the mod ID in the metadata file.

## Java version

The API targets Java 17. Compile your mod with Java 17 or a later JDK. Use `options.release = 17` in Gradle when
you want the output to run on Java 17.

## Adventure text

The API uses Adventure for text. Syrup Library relocates Adventure to this package.

```text
net.syrupstudios.syruplibrary.libs.kyori
```

Import Adventure classes from the relocated package. Use the imports shown here.

```java
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;
```

Do not add a separate Adventure dependency for the API. A copy of Adventure from another mod uses the original
package name, so it does not clash with the relocated copy.

## Locations

`SyrupLocation` is a record. It holds a dimension ID, a position, a yaw, and a pitch. The dimension ID uses the
form `minecraft:overworld`.

Use `withRotation(yaw, pitch)` to get a copy with another rotation.

### Save with Gson

`SyrupLocation` converts to and from Gson objects. Use these methods to store a location in a JSON file.

- `JsonObject toJson()` returns the location as a JSON object.
- `static SyrupLocation fromJson(JsonObject json)` reads a location from a JSON object.

The example shows the JSON fields.

```json
{
  "dim": "minecraft:overworld",
  "pos": [10.5, 64.0, -3.25],
  "yaw": 90.0,
  "pitch": 0.0
}
```

`fromJson` throws `IllegalArgumentException` in these cases.

- `dim` is missing or is not a string.
- `pos` is missing or does not have three numbers.
- `yaw` or `pitch` is missing or is not a number.

Use these methods for saved data. Do not use DataFixerUpper or Minecraft codecs in a universal mod. Their binary
API changes between Minecraft versions, so a jar built for one version can fail on another.

## NBT

The `net.syrupstudios.syruplibrary.api.nbt` package holds a version-free NBT tree. It has no Minecraft classes.
Use it to read and write compound data, such as the player data files of a mod.

The package has these types. All of them implement `SyrupTag`.

| Type | Holds |
|---|---|
| `SyrupCompound` | An ordered map from string keys to tags. |
| `SyrupList` | A list of tags. The first element sets the element kind. |
| `SyrupString` | A string. Create it with `SyrupString.of(value)`. |
| `SyrupNumber` | A number. Its kind is `BYTE`, `SHORT`, `INT`, `LONG`, `FLOAT`, or `DOUBLE`. |
| `SyrupArray` | A byte, int, or long array. Its kind is `BYTE`, `INT`, or `LONG`. |

Compounds and lists can share child tags. Adding a child that would create a cycle throws an
`IllegalArgumentException`.

`SyrupCompound` has these main methods.

- `put(key, tag)` and `get(key)` store and read any tag. `get` returns an `Optional<SyrupTag>`.
- `putByte`, `putShort`, `putInt`, `putLong`, `putFloat`, `putDouble`, `putString`, `putByteArray`,
  `putIntArray`, `putLongArray`, `putList`, and `putCompound` store a typed value.
- `getByte`, `getShort`, `getInt`, `getLong`, `getFloat`, `getDouble`, `getString`, `getByteArray`,
  `getIntArray`, `getLongArray`, `getList`, and `getCompound` read a typed value. Each returns an `Optional`.
- `putUuid(key, uuid)` and `getUuid(key)` store a UUID as an int array of four values, in the same bit order as
  Minecraft.
- `putLocation(key, location)` and `getLocation(key)` store a `SyrupLocation` with the keys `dim`, `pos`, `yaw`,
  and `pitch`.
- `contains(key)`, `remove(key)`, and `keys()` check, delete, and list the keys.
- `copy()` returns a deep copy.

`SyrupSnbt` converts a compound to and from the text form that Minecraft uses for `CompoundTag.toString()`.

- `SyrupSnbt.parse(text)` returns a `SyrupCompound`. It accepts quoted and unquoted keys and strings, the number
  suffixes `b`, `s`, `L`, `f`, and `d`, `true` and `false` as bytes, and the `[B;`, `[I;`, and `[L;` array forms.
- `SyrupSnbt.write(compound, pretty)` returns the text form. Quote keys only when they need quotes.

`parse` throws `IllegalArgumentException` when the text is malformed or has extra text at the end. The message
gives the position of the error.

```java
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.nbt.SyrupSnbt;

SyrupCompound data = SyrupSnbt.parse("{Count:3b,Name:\"Home\"}");
int count = data.getByte("Count").orElse((byte) 0);
data.putString("Name", "Base");
String text = SyrupSnbt.write(data, false);
```

## Players

`SyrupPlayer` is a handle to a player by UUID. The handle stays valid after a respawn or a dimension change.

Most methods throw `IllegalStateException` when the player is offline. The following methods do nothing in that case.

- `sendMessage`
- `sendActionBar`

`teleport` returns `SyrupTeleportResult.PLAYER_OFFLINE` when the player is offline. Call player methods on the
server thread.

`isAlive()` returns true when the player has not died. `isRecentlyHurt()` returns true while the player's hurt
timer is above zero, which happens after the player takes damage. Both methods throw `IllegalStateException`
when the player is offline.

The player state and ability methods below throw `IllegalStateException` when the player is offline.

- **Health, food, and fire.** `health()`, `maxHealth()`, `setHealth(float)`, `setFoodLevel(int)`,
  `setSaturation(float)`, and `clearFire()`.
- **Display name.** `displayName()` reads the player's current display name as plain text, and
  `refreshDisplayName()` broadcasts an updated display name to all online players.
- **Abilities and game mode.** `canFly()`, `setCanFly(boolean)`, `isFlying()`, `setFlying(boolean)`,
  `isInvulnerable()`, `setInvulnerable(boolean)`, `isCreativeOrSpectator()`, and `isSpectator()`.
- **Connection.** `disconnect(Component)` disconnects the online player with the given reason.
- **Speed boost.** `speedBoostPercent(String)` (or `speedBoostPercent(String, UUID)`) and
  `setSpeedBoostPercent(String, double)` (or `setSpeedBoostPercent(String, UUID, double)`) read or set a
  permanent multiplicative modifier on movement speed. `speedBoostPercent` returns `OptionalDouble.empty()`
  when the player has no movement speed attribute, `0.0` when absent, or the percentage when present.
  `setSpeedBoostPercent` returns `false` when the player has no movement speed attribute and `true` otherwise.
  Pass `0.0` to remove the modifier. The optional `UUID` is used on UUID-based Minecraft versions below 1.21
  to keep existing saved modifiers compatible. Keys without a namespace use `minecraft:`. Invalid keys or
  non-finite values throw `IllegalArgumentException`.
- **Raycast.** `raycastTopBlock(double maxDistance)` traces from the player's eye position along the look direction
  up to `maxDistance`. It returns empty when no block is hit, or the top-of-column landing position keeping the
  player's dimension, yaw, and pitch. It throws `IllegalArgumentException` when `maxDistance` is not finite or
  not positive.

### Menus and inventory

- `openWorkstation(SyrupWorkstation, Component)` opens a virtual workstation menu (`CRAFTING`, `ANVIL`,
  `SMITHING`, `STONECUTTER`, `GRINDSTONE`, `LOOM`, or `CARTOGRAPHY`).
- `openTrashcan(Component)` opens a 27-slot chest menu that clears its items when closed.
- `openEnderChest(SyrupPlayer owner, Component)` opens a 27-slot menu backed by the owner's ender chest.
- `openInventoryView(SyrupPlayer target, Component)` opens a 45-slot view of the target's armor, offhand,
  and main inventory.
- `captureInventoryItems(boolean hotbarOnly)` serializes non-empty items from the hotbar or the full
  inventory into `SyrupCompound` tags.
- `giveItems(List<SyrupCompound> items, boolean dropExcess)` decodes and adds items to the player's
  inventory and can drop excess items on the ground. It counts input stacks that were given at least
  in part. A stack counts once when some of it goes into the inventory and the rest drops.
- `equipMainHandAsHat()` moves one item from the main hand to the head slot and returns a `SyrupHatResult`
  (`SUCCESS`, `EMPTY_HAND`, or `BINDING_CURSE`).

Use `SyrupServer.player(uuid)` or `SyrupServer.player(name)` to find an online player. Use
`SyrupServer.offlinePlayer(uuid, name)` to get a handle for a player who may be offline.

`teleport` returns one of these results from `SyrupTeleportResult`.

| Result | Meaning |
|---|---|
| `SUCCESS` | The player moved to the location. |
| `PLAYER_OFFLINE` | The player is not online. |
| `INVALID_DESTINATION` | The position is not finite, outside the world limits, or not spawnable. |
| `UNKNOWN_DIMENSION` | The dimension does not exist on this server. |
| `REJECTED` | The game did not move the player to the exact location. |

## Server

`Syrup.server()` returns the running server, or an empty result when no server runs. `SyrupServer` has these
main methods.

- `onlinePlayers()` lists the online players.
- `broadcast(Component)` sends a message to all players.
- `worldDirectory()` and `levelName()` describe the world save.
- `spawnLocation()` returns the center of the overworld spawn.
- `worldBorder(dimension)` returns a `SyrupWorldBorder` with the dimension's border center and bounds (`centerX`,
  `centerZ`, `minX`, `maxX`, `minZ`, `maxZ`), or empty when the dimension is not loaded.
- `findSafeRandomLocation(dimension, centerX, centerZ, minDistance, maxDistance, maxAttempts, avoidOceans, yaw, pitch)`
  searches for a landing spot within `[minDistance, maxDistance]` blocks of `(centerX, centerZ)` inside
  the world border. A landing spot needs solid support at foot level and clear space without fluids.
  The search can skip ocean biomes in open-sky dimensions. It also works in dimensions with a ceiling, such as the Nether.
  It returns empty when the dimension is unloaded or the search reaches `maxAttempts` without a safe result.
  Invalid distances, non-positive `maxAttempts`, blank dimensions, and non-finite numbers cause an `IllegalArgumentException`.
- `cachedPlayerId(name)`, `cachedPlayerName(uuid)`, and `cachedProfile(name)` look up a player in the profile
  cache. `cachedProfile` returns a `SyrupProfile` with the UUID and the name as the cache stores it. All three
  methods return an empty result when the cache does not hold the entry.
- `itemDisplayName(SyrupCompound)` decodes a serialized item tag and returns its display hover name, or empty
  if the tag is not a valid item.
- `resendCommands()` sends the current command tree to all online players.
- `readCustomStats(customStatId)` reads a `minecraft:custom` stat value for all online players and all offline
  player stats files. Keys without a namespace use `minecraft:`. Invalid keys throw `IllegalArgumentException`.
- `isServerThread()` and `execute(Runnable)` help you run code on the server thread.

Most server methods must run on the server thread. `isServerThread()` and `execute(Runnable)` work from any
thread.

## Commands

Declare commands during initialization with `SyrupCommandRegistrar.register`.

```java
import net.syrupstudios.syruplibrary.api.command.SyrupCommandRegistrar;

SyrupCommandRegistrar.register("my_mod", commands -> {
    commands.everyone("hello", command -> command
            .executes(context -> 1));
    commands.admin("reset", command -> command
            .executes(context -> 1));
});
```

`everyone` uses the default permission for all users. `admin` requires game-master permission by default.
Use `command(name, access, extraRequirement, configure)` to add a source check.

Build command trees with `SyrupCommandBuilders.literal(name)` and `SyrupCommandBuilders.argument(name, type)`.
Use the `SyrupCommandSource` type in your lambdas. The source gives you the player, the location, the server,
and feedback messages.

Call `subcommandPermission` during initialization, outside the `configure` callback. Pass its result to
`.requires(...)` on the subcommand. Use `SyrupCommandSource.hasPermission(node, fallback)` to check dynamic
permission nodes at runtime. See the [Commands guide](../commands/README.md) for the permission nodes.

### Suggestions

`SyrupSuggestions.suggest(values, builder)` adds each value that matches the typed text, ignoring case. A value
matches when the typed text starts it, or starts a word after an underscore in it. For example, `ap` matches
`mega_apple` and `apple_maker`. This is the same rule that vanilla uses for names.

### Child contexts

Child contexts from `getChild()` keep the game's own source type. They do not hold a `SyrupCommandSource`.
Do not cast them to `SyrupCommandSource`. Use the context that Syrup Library passes to your command, suggestion,
or redirect modifier instead.

### Redirects

Brigadier does not check the requirement of a redirect target. It runs the target's children. A redirecting node
keeps its own permission check. The target's children keep their own checks.

In API command trees, a redirect target must be a node of the same tree that is defined earlier. Any other
redirect makes registration fail with `IllegalArgumentException`. This includes a redirect to a node outside
the tree and a redirect on the root command.

## Argument types

Use `SyrupArguments` for Minecraft argument types. Each type works on every supported version.

| Type | Method to create it | Value type | Read the value |
|---|---|---|---|
| Player | `SyrupArguments.player()` | `SyrupPlayer` | `getPlayer(context, name)` |
| Players | `SyrupArguments.players()` | `List<SyrupPlayer>` | `getPlayers(context, name)` |
| UUID | `SyrupArguments.uuid()` | `UUID` | `getUuid(context, name)` |
| Dimension | `SyrupArguments.dimension()` | `String` (dimension ID) | `getDimension(context, name)` |
| Position | `SyrupArguments.position()` | `SyrupLocation` | `getPosition(context, name)` |

The position is resolved against the source. Relative coordinates such as `~ ~ ~` use the source position and
dimension. The player argument accepts a name or a selector such as `@s`.

This example reads the selected player.

```java
import net.syrupstudios.syruplibrary.api.command.SyrupArguments;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandBuilders;

SyrupCommandBuilders.literal("tp_to")
        .then(SyrupCommandBuilders.argument("target", SyrupArguments.player())
                .executes(context -> {
                    var target = SyrupArguments.getPlayer(context, "target");
                    // Use the player here.
                    return 1;
                }));
```

The `get` methods throw a Brigadier `CommandSyntaxException`. Let it leave your command code, or handle it.

## Events

`SyrupEvents` has these events.

| Event | Listener type | When it runs |
|---|---|---|
| `SERVER_STARTED` | `Consumer<SyrupServer>` | After the server starts and loads its worlds. |
| `SERVER_STOPPING` | `Consumer<SyrupServer>` | When the server starts to stop. Players and worlds are still available. |
| `SERVER_TICK` | `Consumer<SyrupServer>` | At the start of each server tick. |
| `PLAYER_JOIN` | `Consumer<SyrupPlayer>` | After a player joins. |
| `PLAYER_LEAVE` | `Consumer<SyrupPlayer>` | When a player leaves. The player is still online. |
| `PLAYER_DEATH` | `Consumer<SyrupPlayer>` | After a player dies, at the place of death. |
| `PLAYER_RESPAWN` | `Consumer<SyrupPlayer>` | After a player respawns. |
| `PLAYER_GAME_MODE_CHANGE` | `Consumer<SyrupPlayer>` | After a player's game mode changes. |
| `PLAYER_CHAT` | `Consumer<SyrupChatEvent>` | When a player sends a chat message. Call `cancel()` to stop the message. |
| `COMMAND_EXECUTE` | `Consumer<SyrupCommandEvent>` | Before a command runs. Call `cancel()` to stop the command. |
| `PLAYER_DISPLAY_NAME` | `Consumer<SyrupDisplayNameEvent>` | When a player's display name or tab list name is built. Use `setNickname`, `prependPrefix`, and `appendSuffix` to change it. |
| `PLAYER_VANILLA_TELEPORT` | `Consumer<SyrupPlayer>` | Before the vanilla `/tp` command moves a player. |

Add a listener in `onInitialize`.

```java
import net.syrupstudios.syruplibrary.api.event.SyrupEvents;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;

SyrupEvents.PLAYER_JOIN.register(player ->
        player.sendMessage(Component.text("Welcome")));
```

All events run on the server thread. If one listener throws an exception, Syrup Library logs it. The other
listeners still run.

## Related guides

- [Client API](../client-api/README.md) covers client plugins, resources, and armor bar drawing.
- [Permission nodes and command rules](../commands/README.md)
- [Teleports with the versioned library](../teleport/README.md)
- [Player profile lookup and caching](../profiles/README.md)
