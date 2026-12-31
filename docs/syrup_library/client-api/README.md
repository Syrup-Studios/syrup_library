---
title: Client API
description: Read client data and replace the armor bar with the version-free API.
---

# Client API

The client API is part of the [version-free API](../api/README.md). Its types are in
`net.syrupstudios.syruplibrary.api.client`. They use Java 17 and have no Minecraft or loader types.
A mod that uses this API can ship one jar for all Minecraft versions and loaders that Syrup Library
supports. Each Syrup Library build supplies the implementation for its version and loader.

## Client plugin

Implement `SyrupClientPlugin` and register events and HUD elements in `onInitializeClient()`.
Syrup Library uses `ServiceLoader` to find client plugins. It initializes them once on the physical
client, after the common plugins. A dedicated server does not load client plugins.

Put the following service file in your jar.

```text
META-INF/services/net.syrupstudios.syruplibrary.api.client.SyrupClientPlugin
```

List the full class name of each client plugin on a separate line. For the example below, use
`com.example.mymod.MyClientPlugin`.

## Local player and options

| Method | Result |
|---|---|
| `SyrupClient.isSupported()` | True when the installed library build implements the client API. |
| `SyrupClient.player()` | An `Optional<SyrupClientPlayer>`. It is empty when there is no local player. It holds the same instance while the underlying player object stays the same. |
| `SyrupClient.glintStrength()` | The glint strength video option, from 0.0 to 1.0. The default is 1.0. |
| `SyrupClient.glintSpeed()` | The glint speed video option, from 0.0 to 1.0. The default is 0.5. |

`SyrupClientPlayer.armorValue()` returns the player's armor value.
`SyrupClientPlayer.armor()` returns a list with one `SyrupArmorPiece` per occupied armor slot. The
`SyrupArmorSlot` order is `FEET`, `LEGS`, `CHEST`, then `HEAD`.

### Armor piece

| Field | Meaning |
|---|---|
| `slot` | The occupied armor slot. |
| `itemId` | The item registry ID. |
| `assetId` | The armor material or equipment asset ID. It is `null` when the item has no armor asset for this slot. |
| `armorPoints` | The armor points from this item in this slot. On versions with equippable components, the calculation starts from zero armor and uses only this item's modifiers. |
| `glint` | True if the item has a glint. |
| `damage` | The current item damage. |
| `dyeColor` | The RGB color of leather armor, including the default color for undyed leather. It is `null` for other items. |
| `trim` | The `SyrupArmorTrim`, or `null` if there is no trim. |

### Armor trim

| Field | Meaning |
|---|---|
| `patternAssetId` | The trim pattern asset ID, such as `minecraft:sentry`. |
| `materialId` | The trim material registry ID, such as `minecraft:amethyst`. |
| `color` | The RGB color from the material description style. It is `0xFFFFFF` if the style has no color. |

## Client resources

`SyrupResources` reads from the client resource manager. Use IDs in the form `namespace:path`.
Include the file extension when it is part of the path, as in `my_mod:textures/gui/armor.png`.

- `exists(id)` returns true if the resource exists.
- `open(id)` returns an `Optional<InputStream>`. It is empty if the resource is missing. Close the
  stream after use. This method can throw `IOException`.

`SyrupClientEvents.RESOURCE_RELOAD` runs on the render thread after client resources reload.
Register a `Runnable` with `RESOURCE_RELOAD.register(listener)` to clear or refresh cached resources.

## Armor bar replacement

Call `SyrupHud.replaceArmorBar(modId, element)` with your mod ID and a `SyrupHudElement`.
Only one replacement can register. The method returns true on success. It returns false if the
client API is unavailable or a replacement is already registered.

`SyrupHudElement.render(gui, top)` runs once per frame when the survival HUD is visible and the
player is present. The row starts at the GUI y coordinate `top` and is nine pixels high. Return
true when you draw a row to reserve its height in the HUD. Return false to hide the original row.
If the renderer throws a runtime exception, the original renderer runs.

When Overflowing Bars is loaded and the build supports its integration, the replacement also takes
over its armor row. Syrup Library passes the row position from Overflowing Bars to the same element
and skips the original armor row when the replacement completes.

### GUI draw methods

Use the `SyrupGui` passed to `render` for that frame. Colors are ARGB. Draw calls use the default
GUI blend unless specified.

| Method | Use |
|---|---|
| `guiWidth()`, `guiHeight()` | Get the scaled GUI width and height. |
| `blit(texture, x, y, u, v, width, height, textureWidth, textureHeight, argb)` | Draw a texture region with an ARGB tint. Give the texture ID, destination position, source position, region size, and full texture size. |
| `blitSprite(sprite, x, y)` | Draw a built-in armor sprite. Use `ARMOR_EMPTY`, `ARMOR_HALF`, or `ARMOR_FULL` from `SyrupHudSprite`. |
| `blitGlint(x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, argb)` | Draw the enchanted item glint texture using the blend for the active Minecraft version. Give the destination size and source region size separately. |
| `fill(x1, y1, x2, y2, argb)` | Fill a rectangle with a color. |
| `enableScissor(x1, y1, x2, y2)`, `disableScissor()` | Clip drawing to a rectangle, then end clipping. |

### Known limits

- On Minecraft 1.21.2 to 1.21.5, `blitGlint` uses a translucent overlay to keep the icon visible. All other supported releases use additive blending.

## Client-only mod metadata

Use the loader files and empty Forge and NeoForge `@Mod` classes from the
[version-free API guide](../api/README.md#mod-metadata). Declare `syrup_library` as a dependency
and require version 0.8.0 or later.

- In `fabric.mod.json`, set `"environment": "client"`.
- In `META-INF/mods.toml` and `META-INF/neoforge.mods.toml`, set
  `displayTest = "IGNORE_ALL_VERSION"` in your `[[mods]]` entry. Set `side = "CLIENT"`
  in the dependency entry for `syrup_library`.

## Example plugin

This plugin draws one full armor icon at the left edge of the armor row when the player has armor
points.

```java
package com.example.mymod;

import net.syrupstudios.syruplibrary.api.client.SyrupClient;
import net.syrupstudios.syruplibrary.api.client.SyrupClientPlugin;
import net.syrupstudios.syruplibrary.api.client.SyrupHud;
import net.syrupstudios.syruplibrary.api.client.SyrupHudSprite;

public final class MyClientPlugin implements SyrupClientPlugin {
    @Override
    public void onInitializeClient() {
        SyrupHud.replaceArmorBar("my_mod", (gui, top) -> {
            var player = SyrupClient.player();
            if (player.isEmpty() || player.get().armorValue() <= 0) {
                return false;
            }

            gui.blitSprite(SyrupHudSprite.ARMOR_FULL, gui.guiWidth() / 2 - 91, top);
            return true;
        });
    }
}
```
