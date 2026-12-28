plugins {
    id("fabric-loom")
    kotlin("jvm").version(System.getProperty("kotlin_version"))
    id("org.jlleitschuh.gradle.ktlint") version "12.0.3"
}
base {
    archivesName.set(project.extra["archives_base_name"] as String)
}
version = project.extra["mod_version"] as String
group = project.extra["maven_group"] as String
val resourceProperties =
    mapOf(
        "version" to project.extra["mod_version"] as String,
        "fabricloader" to project.extra["loader_version"] as String,
        "fabric_api" to project.extra["fabric_version"] as String,
        "fabric_language_kotlin" to project.extra["fabric_language_kotlin_version"] as String,
        "minecraft" to project.extra["minecraft_version"] as String,
        "java" to project.extra["java_version"] as String,
        "xaero_minimap" to project.extra["xaero_minimap_version"] as String,
        "xaero_fairplay" to project.extra["xaero_fairplay_version"] as String,
        "waystones" to project.extra["waystones_version"] as String,
        "fwaystones" to project.extra["fwaystones_version"] as String,
    )
repositories {
    maven("https://cursemaven.com/")
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
    maven("https://maven.twelveiterations.com/repository/maven-public/")
    maven("https://maven.shedaniel.me/")
    maven("https://maven.blamejared.com/")
}
dependencies {
    minecraft("com.mojang:minecraft:${project.extra["minecraft_version"]}")
    mappings("net.fabricmc:yarn:${project.extra["yarn_mappings"]}:v2")
    modImplementation("net.fabricmc:fabric-loader:${project.extra["loader_version"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${project.extra["fabric_version"]}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${project.extra["fabric_language_kotlin_version"]}")

    // Allow xaerominimap or xaerominimapfairplay (same API)
    modApi("maven.modrinth:xaeros-minimap:${project.extra["xaero_minimap_maven_version"]}")
    modRuntimeOnly("maven.modrinth:xaeros-minimap:${project.extra["xaero_minimap_maven_version"]}")
    // Support either fabric waystones mods (or both!)
    modApi("net.blay09.mods:balm-fabric:${project.extra["balm_version"]}")
    modRuntimeOnly("net.blay09.mods:balm-fabric:${project.extra["balm_version"]}")
    modApi("net.blay09.mods:waystones-fabric:${project.extra["waystones_version"]}")
    modRuntimeOnly("net.blay09.mods:waystones-fabric:${project.extra["waystones_version"]}")

    modApi("maven.modrinth:fwaystones:${project.extra["fwaystones_version"]}")
    modRuntimeOnly("maven.modrinth:fwaystones:${project.extra["fwaystones_version"]}")
}
tasks {
    val javaVersion = JavaVersion.toVersion((project.extra["java_version"] as String).toInt())
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        sourceCompatibility = javaVersion.toString()
        targetCompatibility = javaVersion.toString()
        options.release.set(javaVersion.toString().toInt())
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(javaVersion.toString()))
        }
    }
    jar { from("LICENSE") { rename { "${it}_${base.archivesName.get()}" } } }
    processResources {
        inputs.properties(resourceProperties)
        filesMatching("fabric.mod.json") {
            expand(resourceProperties)
        }
        filesMatching("*.mixins.json") { expand(mapOf("java" to project.extra["java_version"] as String)) }
    }
    java {
        toolchain { languageVersion.set(JavaLanguageVersion.of(javaVersion.toString())) }
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
        withSourcesJar()
    }
}
