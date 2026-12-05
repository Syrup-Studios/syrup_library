# 0.7.0

- Each jar now supports a range of Minecraft versions. Added Fabric jars for 1.20.2 to 1.20.4, and Fabric and NeoForge jars for 1.21.2 to 1.21.8.
- Literal subcommands of commands declared with `SyrupCommands` now get `<modId>.command.<path>` permission nodes automatically.
- The Fabric Permissions API is no longer bundled. Permission mods such as LuckPerms ship it. Without it, the default permissions apply.
- The config screen uses its own scroll area instead of the vanilla list widget.
- Text config values use a single-line text field.
- `SyrupProfiles.setProfileResolver` is also required on Minecraft 1.20.2 to 1.20.4.
