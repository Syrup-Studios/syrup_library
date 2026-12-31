# Development and publishing

## Build targets

The repository targets Syrup Library `0.8.1`.
[Stonecutter properties](../stonecutter.properties.yaml) define dependency versions and release ranges.
[Gradle settings](../settings.gradle.kts) define the build targets.

| Target prefix | Fabric releases | Forge releases | NeoForge releases | Java |
|---|---|---|---|---|
| 1.20.1 | 1.20 to 1.20.1 | 1.20.1 | | 17 |
| 1.20.2 | 1.20.2 to 1.20.4 | | | 17 |
| 1.21.1 | 1.20.5 to 1.21.1 | | 1.20.6 to 1.21.1 | 21 |
| 1.21.2 | 1.21.2 to 1.21.5 | | 1.21.3 to 1.21.5 | 21 |
| 1.21.6 | 1.21.6 to 1.21.8 | | 1.21.6 to 1.21.8 | 21 |
| 1.21.11 | 1.21.9 to 1.21.11 | | 1.21.9 to 1.21.11 | 21 |
| 26.1 | 26.1 to 26.1.2 | | 26.1.2 | 25 |
| 26.2 | 26.2 | | 26.2 | 25 |
| 26.3 | 26.3 | | 26.3 | 25 |
| 26.4 | 26.4 to 26.4.1 | | 26.4 | 25 |
| 26.4.1 | | | 26.4.1 | 25 |

Join the target prefix and the loader name with a hyphen to get the Gradle project name.
For example, the `1.21.6-fabric` project uses Minecraft 1.21.8 for its build and Maven version suffix.
NeoForge 26.4.1 has its own target because its permission API is not compatible with 26.4. It needs NeoForge `26.4.1.4-beta` or later.
The Java column gives the game and build toolchain version. The Gradle daemon uses Java 25.

## Build and run

Run these commands from the repository root. Build all configured targets with `./gradlew build`.

Run `./gradlew :1.20.1-fabric:buildAndCollect` to build one target and copy its jars to `build/libs/0.8.1/`.

Run `./gradlew :1.20.1-fabric:runClient` to start the Fabric development client.
Run `./gradlew :1.20.1-forge:runServer` to start the Forge development server.
Loader run configurations use the shared `run/` directory.

## Maven publishing

The Maven repository is `https://maven.syrupstudios.net/releases/`. Set credentials before
running `publish`.

```shell
ORG_GRADLE_PROJECT_syrupStudiosUsername=your-username \
ORG_GRADLE_PROJECT_syrupStudiosPassword=your-password \
./gradlew :1.20.1-fabric:publish
```

The native Gradle credential names are `syrupStudiosUsername` and `syrupStudiosPassword`.
Put them in the user-level Gradle properties file, or provide
`ORG_GRADLE_PROJECT_syrupStudiosUsername` and `ORG_GRADLE_PROJECT_syrupStudiosPassword`.

## CurseForge and Modrinth publishing

Project IDs are in `stonecutter.properties.yaml`. The preferred token setup is the user-level
Gradle properties file at `~/.gradle/gradle.properties`.

```properties
publish.curseforge_token=your-token
publish.modrinth_token=your-token
```

Gradle properties named `CURSEFORGE_TOKEN` and `MODRINTH_TOKEN` are also supported. Environment
variables are the fallback.

```shell
CURSEFORGE_TOKEN=your-token \
MODRINTH_TOKEN=your-token \
./gradlew publishMods --no-parallel
```

For each service, lookup checks its lowercase `publish.*_token` Gradle property, its uppercase
Gradle property, then its environment variable. Both tokens are required for a real
upload. Publishing runs in dry-run mode automatically only when at least one token is absent
from all supported Gradle-property and environment sources.

The release type is beta. Publish tasks read the root [changelog](../CHANGELOG.md). Keep this file in place.
