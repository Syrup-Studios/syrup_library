---
title: Syrup Library
description: Add Syrup Library to your mod and learn about its config system.
---

# Syrup Library

Syrup Library supplies a JSON5 config system for mods. Each config value has a specified Java data type.

The config system has these functions.

- Create a config file from a specification.
- Add comments to a new config file.
- Load and validate values.
- Add missing values to an existing file.
- Reload values while the game is open.
- Keep restart-required values unchanged until the next game start.
- Keep the last valid values active if a file does not load.

The same config code works with all supported mod loaders.

## Teleport documentation

Use the [teleport guide](teleport/README.md) to capture locations and teleport players.

## SNBT documentation

Use the [SNBT guide](snbt/README.md) to format and parse SNBT compounds.

## Add Syrup Library

The repository targets Syrup Library `0.8.1`. These examples use the Minecraft 1.20.1 Fabric build.
Use the [build target table](../development.md#build-targets) to select a jar for your game version and loader.

Use this coordinate format for the versioned library.

```text
net.syrupstudios:syrup_library:0.8.1+<build-minecraft-version>-<loader>
```

Add the Syrup Studios Maven repository and the dependency to `build.gradle.kts`.

```kotlin
repositories {
    maven("https://maven.syrupstudios.net/releases/")
}

dependencies {
    modImplementation("net.syrupstudios:syrup_library:0.8.1+1.20.1-fabric")
}
```

Add Syrup Library to the `depends` object in `fabric.mod.json`.

```json
{
  "depends": {
    "fabricloader": ">=0.19.2",
    "minecraft": "1.20.1",
    "java": ">=17",
    "syrup_library": ">=0.8.0"
  }
}
```

Users must install Syrup Library with your mod.

If you use the old typed config API, stay on version `0.2.0` or migrate to `ConfigValue<T>` and rebuild.

## Other guides

- Use the [commands guide](commands/README.md) to declare command names, aliases, and permissions.
- Use the [item data guide](item-data/README.md) to read and update custom item data.
- Use the [player profiles guide](profiles/README.md) to resolve and cache player profiles.
- Use the [version-free API](api/README.md) to build one jar for all supported releases and loaders.
- Use the [client API](client-api/README.md) to access client resources and render HUD elements.

## Config documentation

Use the [config guide](config/README.md) to create and use configs in your mod.
