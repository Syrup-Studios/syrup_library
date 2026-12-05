import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

// Version-free API. It must not reference Minecraft or loader classes, so one compiled jar works on every
// supported Minecraft version and loader. Libraries that Minecraft ships are compile-only, at the versions
// of the oldest supported release (1.20.1), so the API only links against members those versions have.
plugins {
    `java-library`
    `maven-publish`
    id("com.gradleup.shadow") version "9.6.1"
}

group = rootProject.property("mod.group") as String
version = rootProject.property("mod.version") as String
base.archivesName = rootProject.property("mod.id").toString() + "-api"

repositories {
    mavenCentral()
    maven("https://libraries.minecraft.net/") { name = "Minecraft Libraries" }
}

val adventureVersion = "4.25.0"
val adventure: Configuration = configurations.create("adventure")

dependencies {
    adventure("net.kyori:adventure-api:$adventureVersion")
    adventure("net.kyori:adventure-text-serializer-legacy:$adventureVersion")

    compileOnly("com.mojang:brigadier:1.1.8")
    compileOnly("com.google.code.gson:gson:2.10.1")
    compileOnly("org.slf4j:slf4j-api:2.0.1")
    compileOnly("org.jetbrains:annotations:24.0.1")
    compileOnly("de.marhali:json5-java:" + rootProject.property("deps.json5"))
}

// Annotations are only needed at compile time.
adventure.exclude(group = "org.jetbrains", module = "annotations")

// Adventure is relocated so it cannot clash with copies that other mods ship.
val relocatedAdventure = tasks.register<ShadowJar>("relocatedAdventure") {
    archiveClassifier = "adventure"
    configurations = listOf(adventure)
    relocate("net.kyori", "net.syrupstudios.syruplibrary.libs.kyori")
    mergeServiceFiles()
    exclude("META-INF/maven/**", "META-INF/versions/**", "module-info.class")
    doLast {
        val jarFile = archiveFile.get().asFile
        val tempFile = File(jarFile.parentFile, "${jarFile.name}.tmp")
        try {
            ZipFile(jarFile).use { zip ->
                ZipOutputStream(tempFile.outputStream().buffered()).use { out ->
                    zip.entries().asSequence().forEach { entry ->
                        out.putNextEntry(ZipEntry(entry.name))
                        if (entry.name == "META-INF/MANIFEST.MF") {
                            out.write("Manifest-Version: 1.0\r\n".toByteArray())
                        } else {
                            zip.getInputStream(entry).copyTo(out)
                        }
                        out.closeEntry()
                    }
                }
            }
            Files.move(
                tempFile.toPath(),
                jarFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        } finally {
            Files.deleteIfExists(tempFile.toPath())
        }
    }
}

dependencies {
    api(files(relocatedAdventure))
}

java {
    withSourcesJar()
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(17)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

// The published API jar contains the relocated Adventure classes, so consumers need nothing else.
tasks.jar {
    manifest.attributes["FMLModType"] = "GAMELIBRARY"
    dependsOn(relocatedAdventure)
    from(relocatedAdventure.map { zipTree(it.archiveFile) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.named("shadowJar") { enabled = false }

publishing {
    val json5Version = rootProject.property("deps.json5").toString()
    publications {
        create<MavenPublication>("api") {
            artifactId = base.archivesName.get()
            artifact(tasks.jar)
            artifact(tasks.named("sourcesJar"))
            pom.withXml {
                val dependencies = asNode().appendNode("dependencies")
                listOf(
                    Triple("com.mojang", "brigadier", "1.1.8"),
                    Triple("com.google.code.gson", "gson", "2.10.1"),
                    Triple("org.slf4j", "slf4j-api", "2.0.1")
                ).forEach { (group, name, version) ->
                    val node = dependencies.appendNode("dependency")
                    node.appendNode("groupId", group)
                    node.appendNode("artifactId", name)
                    node.appendNode("version", version)
                    node.appendNode("scope", "compile")
                }
                val json5 = dependencies.appendNode("dependency")
                json5.appendNode("groupId", "de.marhali")
                json5.appendNode("artifactId", "json5-java")
                json5.appendNode("version", json5Version)
                json5.appendNode("scope", "compile")
            }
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
