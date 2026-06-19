plugins {
    id("maven-publish")
    id("dev.kikugie.loom-back-compat")
}

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_1_8
}

// Global properties
val mavenGroup = property("mod.group") as String
val modVersion = property("mod.version") as String
val modId = property("mod.id") as String

// Per version properties
val minecraftVersion = stonecutter.current.version
val minecraftTargets = sc.properties["mc.targets"] as String

val loaderVersion = sc.properties["deps.fabric_loader"] as String
val meteorVersion = sc.properties["deps.meteor_version"] as String
val yarnBuild = sc.properties["deps.yarn_build"] as String

base {
    archivesName = modId
    version = "${modVersion}+mc${minecraftVersion}"
    group = mavenGroup
}

repositories {
    maven {
        name = "meteor-maven"
        url = uri("https://maven.meteordev.org/releases")
    }
    maven {
        name = "meteor-maven-snapshots"
        url = uri("https://maven.meteordev.org/snapshots")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    mappings("net.fabricmc:yarn:${minecraftVersion}+build.${yarnBuild}:v2")

    modImplementation("net.fabricmc:fabric-loader:${loaderVersion}")
    modImplementation("meteordevelopment:meteor-client:${meteorVersion}")
}

tasks {
    processResources {
        val propertyMap = mapOf(
            "version" to modVersion,
            "mc_targets" to minecraftTargets
        )

        inputs.properties(propertyMap)

        filteringCharset = "UTF-8"

        filesMatching("fabric.mod.json") {
            expand(propertyMap)
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        from(loomx.modJar.map { it.archiveFile })
        into(rootProject.layout.projectDirectory.dir("build/libs/${modVersion}"))
        dependsOn("build")
    }

    if (stonecutter.current.isActive) {
        register("buildActive") {
            group = "project"
            dependsOn(named("buildAndCollect"))
        }

        register("runActive") {
            group = "project"
            dependsOn(named("runClient"))
        }
    }

    jar {
        inputs.property("archivesName", project.base.archivesName.get())

        from("LICENSE") {
            rename { "${it}_${inputs.properties["archivesName"]}" }
        }
    }

    java {
        targetCompatibility = requiredJava
        sourceCompatibility = requiredJava
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release = requiredJava.majorVersion.toInt()
        options.compilerArgs.add("-Xlint:deprecation")
        options.compilerArgs.add("-Xlint:unchecked")
    }
}
