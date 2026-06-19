plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.8" /* [SC] DO NOT EDIT */

tasks.register("buildAllAndCollect") {
    group = "build"
    description = "Builds all Stonecutter versions and collects the mod jars into build/libs/<modVersion>/"
    stonecutter.versions.forEach { ver ->
        dependsOn(":${ver.version}:buildAndCollect")
    }
}

// No version-specific replacements needed — all targets use Yarn mappings with identical API names.
