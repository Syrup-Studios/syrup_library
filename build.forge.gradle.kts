
plugins {
    id("net.neoforged.moddev.legacyforge")
    id("neoforge-mutex")
    id("me.modmuss50.mod-publish-plugin")
    `maven-publish`
}

val mcVersion = stonecutter.current.version
val forgeVersion = property("deps.forge_version") as String
val packFormat = (property("deps.pack_format") as String).toInt()
val requiredJava = when {
    stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    stonecutter.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    stonecutter.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}
val json5Dependency = "de.marhali:json5-java:" + property("deps.json5")
val forgeMinecraftRange: String = stonecutter.properties["mod.forge_mc_range"]

version = "${property("mod.version")}+$mcVersion-forge"
group = property("mod.group") as String
base.archivesName = property("mod.id") as String

legacyForge {
    setVersion("$mcVersion-$forgeVersion")
    runs {
        create("client") {
            client()
            gameDirectory = rootProject.file("run")
        }
        create("server") {
            server()
            gameDirectory = rootProject.file("run")
        }
    }
    mods.create(property("mod.id") as String) { sourceSet(sourceSets.main.get()) }
}

mixin {
    add(sourceSets.main.get(), "syrup_library.refmap.json")
    config("syrup_library.mixins.json")
    config("syrup_library.client.mixins.json")
    config("syrup_library.compat.mixins.json")
}

dependencies {
    implementation(project(":api"))
    jarJar(project(":api"))
    implementation(json5Dependency)
    add("additionalRuntimeClasspath", json5Dependency)
    jarJar(json5Dependency)
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

sourceSets.main {
    java.exclude(
        "**/loaders/fabric/**",
        "**/loaders/neoforge/**"
    )
}

java {
    withSourcesJar()
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod.version"),
        "mc" to forgeMinecraftRange,
        "forge" to forgeVersion.substringBefore('.'),
        "packFormat" to packFormat,
        "modName" to project.property("mod.name"),
        "modId" to project.property("mod.id"),
        "modDescription" to project.property("mod.description"),
        "authors" to project.property("mod.authors"),
        "license" to project.property("mod.license")
    )
    inputs.properties(props)
    from(rootProject.file("src/main/templates")) {
        include("pack.mcmeta")
        expand(props)
    }
    filesMatching("META-INF/mods.toml") { expand(props) }
    filesMatching("syrup_library.mixins.json") { expand(mapOf("refmap" to "syrup_library.refmap.json")) }
    val clientMixins = ""
    inputs.property("clientMixins", clientMixins)
    filesMatching("syrup_library.client.mixins.json") {
        expand(mapOf("refmap" to "syrup_library.refmap.json", "clientMixins" to clientMixins))
    }
    filesMatching("syrup_library.compat.mixins.json") {
        expand(mapOf("refmap" to "syrup_library.refmap.json"))
    }
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml",
        "syrup_library.fabric.mixins.json", "syrup_library.26_4.mixins.json")
}

tasks.jar {
    manifest.attributes("MixinConfigs" to "syrup_library.mixins.json,syrup_library.client.mixins.json,syrup_library.compat.mixins.json")
}

val reobfJarTask = tasks.named<org.gradle.jvm.tasks.Jar>("reobfJar")

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds mod jars and copies results to `build/libs/{mod version}/`"
    inputs.property("version", project.property("mod.version"))
    from(reobfJarTask, tasks.named("sourcesJar"))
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

// Use mod.forge_mc_releases when it defines a release list for this loader.
val compatibleVersions = (findProperty("mod.forge_mc_releases") ?: findProperty("mod.mc_releases"))
    ?.toString()?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
val outputFile = reobfJarTask.flatMap { it.archiveFile }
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
    displayName = "${project.property("mod.name")} ${project.property("mod.version")} - Forge ${mcVersion}"
    changelog = changelogText
    type = BETA
    modLoaders.add(project.name.substringAfterLast('-'))
    curseforge {
        projectId = property("publish.curseforge").toString()
        accessToken = curseForgeToken
        compatibleVersions.forEach { minecraftVersions.add(it) }
        client = true
        server = true
    }
    modrinth {
        projectId = property("publish.modrinth").toString()
        accessToken = modrinthToken
        compatibleVersions.forEach { minecraftVersions.add(it) }
        environment = CLIENT_OR_SERVER
    }
}
