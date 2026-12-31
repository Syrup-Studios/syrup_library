# 0.8.1

- Added Minecraft 26.4.1 support for Fabric and NeoForge.
- The Fabric 26.4 build now covers 26.4 and 26.4.1.
- Added a separate NeoForge build for 26.4.1. It needs NeoForge 26.4.1.4-beta or later.
- Config saves no longer overwrite values that changed on disk. The save fails, and a reload is necessary first.
- Random safe locations now need solid ground at foot level and space for a standing player.
- The original armor bar now shows when a replacement armor bar fails.
- Fixed armor points for items with multiplier modifiers.
- Armor pieces without an armor asset now have a null `assetId`.
- NBT compounds and lists now reject a tag that contains itself.
- The profile cache now has a limit of 1,024 entries. Fixed parallel profile lookups that could update a cleared cache.
- Forge and NeoForge JARs no longer contain unused mixin configs.
- Fixed `/hat` on Fabric 1.21.5. It stopped the server when the player already wore a helmet.
- Fixed armor data and custom item data on Fabric 1.21.5.
- Fixed the armor bar replacement with Overflowing Bars on Fabric 1.21.1.
