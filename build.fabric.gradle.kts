plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin")
    `maven-publish`
}

// compat.* properties compile this node's source against another Minecraft release in its range.
// They apply only to the node named by compat.target.
val compatTarget = findProperty("compat.target") == project.name
fun compatOr(key: String, fallback: String): String =
    findProperty("compat.$key")?.takeIf { compatTarget }?.toString() ?: fallback
val minecraftVersion = compatOr("mc", stonecutter.current.version)
val requiredJava = when {
    stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    stonecutter.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    stonecutter.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}
val fabricMinecraftRange: String = stonecutter.properties["mod.fabric_mc_range"]

version = "${property("mod.version")}+$minecraftVersion-fabric"
group = property("mod.group") as String
base.archivesName = property("mod.id") as String

repositories {
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://maven.terraformersmc.com/", "Terraformers", "com.terraformersmc")
    strictMaven("https://repo.maven.apache.org/maven2/", "Maven Central", "me.lucko")
}

dependencies {
    implementation(project(":api"))
    include(project(":api"))
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()
    val json5Dependency = "de.marhali:json5-java:" + property("deps.json5")
    implementation(json5Dependency)
    add("include", json5Dependency)

    modImplementation("net.fabricmc:fabric-loader:" + compatOr("fabric_loader", property("deps.fabric_loader").toString()))
    modImplementation("net.fabricmc.fabric-api:fabric-api:" + compatOr("fabric_api", property("deps.fabric_api").toString()))
    (findProperty("compat.lucko_permission_api")?.takeIf { compatTarget } ?: findProperty("deps.lucko_permission_api"))?.let {
        // Not bundled. Permission mods such as LuckPerms ship this API, and the library uses it only when loaded.
        modCompileOnly("me.lucko:fabric-permissions-api:$it") {
            exclude(group = "net.fabricmc.fabric-api")
        }
    }
    // Runtime variant exposes Fabric API types referenced by widened Minecraft signatures.
    val modMenu = "com.terraformersmc:modmenu:" + compatOr("mod_menu", property("deps.mod_menu").toString())
    modCompileOnly(modMenu) {
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage::class.java, Usage.JAVA_RUNTIME))
        }
    }
    modLocalRuntime(modMenu)
}

loom {
    fabricModJsonPath.set(rootProject.file("src/main/resources/fabric.mod.json"))
    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }
    runConfigs.configureEach {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

sourceSets.main {
    java.exclude(
        "**/loaders/forge/**",
        "**/loaders/neoforge/**"
    )
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod.version"),
        "mc" to fabricMinecraftRange,
        "modName" to project.property("mod.name"),
        "modId" to project.property("mod.id"),
        "modDescription" to project.property("mod.description"),
        "authors" to project.property("mod.authors"),
        "license" to project.property("mod.license"),
        "fl" to project.property("deps.fabric_loader"),
        "java" to requiredJava.majorVersion
    )

    inputs.properties(props)
    val hasCommandMixins = stonecutter.current.parsed >= "26.4"
    inputs.property("hasCommandMixins", hasCommandMixins)
    filesMatching("fabric.mod.json") {
        expand(props)
        if (hasCommandMixins) filter { line ->
            if (line.contains("\"mixins\": [")) "$line\n    \"syrup_library.26_4.mixins.json\"," else line
        }
    }
    val useCommandMixinSelector = project.name == "1.20.2-fabric"
    inputs.property("useCommandMixinSelector", useCommandMixinSelector)
    filesMatching("syrup_library.mixins.json") {
        expand(mapOf("refmap" to ""))
        filter { line ->
            if (line.contains("\"refmap\": \"\"")) {
                if (useCommandMixinSelector) "  \"plugin\": \"net.syrupstudios.syruplibrary.mixin.CommandMixinSelector\"," else ""
            } else line
        }
    }
    val clientMixins = if (stonecutter.current.parsed < "1.21.11") "\"FabricArmorMixin\"" else ""
    inputs.property("clientMixins", clientMixins)
    filesMatching("syrup_library.client.mixins.json") {
        expand(mapOf("refmap" to "", "clientMixins" to clientMixins))
        filter { line -> if (line.contains("\"refmap\": \"\"")) "" else line }
    }
    filesMatching("syrup_library.compat.mixins.json") {
        expand(mapOf("refmap" to ""))
        filter { line -> if (line.contains("\"refmap\": \"\"")) "" else line }
    }
    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml")
    if (!hasCommandMixins) exclude("syrup_library.26_4.mixins.json")
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds mod jars and copies results to `build/libs/{mod version}/`"
    inputs.property("version", project.property("mod.version"))
    from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = base.archivesName.get()
        }
    }
    repositories {
        maven {
            name = "syrupStudios"
            url = uri("https://maven.syrupstudios.net/releases/")
            credentials(PasswordCredentials::class)
        }
    }
}

// mod.fabric_mc_releases overrides mod.mc_releases when this loader covers different releases.
val compatibleVersions = (findProperty("mod.fabric_mc_releases") ?: findProperty("mod.mc_releases"))
    ?.toString()?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
val outputFile = loomx.modJar.flatMap { it.archiveFile }
val changelogText = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText
val curseForgeToken = providers.gradleProperty("publish.curseforge_token")
    .orElse(providers.gradleProperty("CURSEFORGE_TOKEN"))
    .orElse(providers.environmentVariable("CURSEFORGE_TOKEN"))
val modrinthToken = providers.gradleProperty("publish.modrinth_token")
    .orElse(providers.gradleProperty("MODRINTH_TOKEN"))
    .orElse(providers.environmentVariable("MODRINTH_TOKEN"))

publishMods {
    file.set(outputFile)
    dryRun = curseForgeToken.isPresent.not() || modrinthToken.isPresent.not()
    version = project.version.toString()
    displayName = "${project.property("mod.name")} ${project.property("mod.version")} - Fabric ${minecraftVersion}"
    changelog = changelogText
    type = BETA
    modLoaders.add(project.name.substringAfterLast('-'))
    curseforge {
        projectId = property("publish.curseforge").toString()
        accessToken = curseForgeToken
        compatibleVersions.forEach { minecraftVersions.add(it) }
        client = true
        server = true
        requires("fabric-api")
    }
    modrinth {
        projectId = property("publish.modrinth").toString()
        accessToken = modrinthToken
        compatibleVersions.forEach { minecraftVersions.add(it) }
        environment = CLIENT_OR_SERVER
        requires("fabric-api")
    }
}
