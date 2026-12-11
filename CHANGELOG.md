# 0.8.0

- Added the client API with a plugin entry point, player armor data, client resources, and a resource reload event.
- Added armor bar HUD replacement with Overflowing Bars support.
- Added separate Fabric and NeoForge builds for 1.21.6 to 1.21.8, 26.2, and 26.3.
- The 1.21.2 build now covers 1.21.2 to 1.21.5. On NeoForge, it starts at 1.21.3.
- The 26.1 build now covers 26.1 to 26.1.2. On NeoForge, it covers 26.1.2 only.
- Fabric builds now list Fabric API as a required dependency on CurseForge and Modrinth.
- Overflowing Bars integration works on all builds.
- Fixed a startup crash on Fabric 1.20.3 and 1.20.4 (command execution mixin).
- Fixed the 1.21.1 builds on Minecraft 1.20.5 and 1.20.6 (binding curse check, NeoForge config screen).
- Fixed player leave listeners that saw the leaving player as offline, so mods can save player data on leave.
