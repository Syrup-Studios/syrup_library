plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.147" apply false
}

stonecutter active "1.21.1-fabric"

val compatTarget = providers.gradleProperty("compat.target").orNull
val compatMinecraft = providers.gradleProperty("compat.mc").orNull

stonecutter {
    parameters {
        val (version, loader) = current.project.split('-', limit = 2)
        properties { tags(version, loader) }
        constants.match(loader, "fabric", "forge", "neoforge")
        // The resource ID keeps the same intermediary name across this range.
        if (current.project == "1.21.11-fabric" && current.project == compatTarget &&
            compatMinecraft in listOf("1.21.9", "1.21.10")) {
            replacements.string(true) { replace("Identifier", "ResourceLocation") }
        }
    }
}
