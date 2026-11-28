import org.gradle.api.plugins.JavaPlugin
import org.gradle.language.jvm.tasks.ProcessResources
import rarecreeper.ArchiveOpsBridge

plugins {
    id("rarecreeper.java-conventions")
}

extensions.extraProperties["rareCreeperArchiveOps"] =
    objects.newInstance<ArchiveOpsBridge>().archiveOperations

fun prop(name: String, fallback: String = ""): String =
    providers.gradleProperty(name).orElse(fallback).get()

val localLicense = rootProject.layout.projectDirectory.file("LICENSE")
val licenseFile = if (localLicense.asFile.exists()) {
    localLicense
} else {
    rootProject.layout.projectDirectory.file("../../LICENSE")
}

tasks.named<ProcessResources>(JavaPlugin.PROCESS_RESOURCES_TASK_NAME) {
    val packFormat = prop("pack_format", prop("pack_format_1_20_1", "15"))
    val props = mapOf(
        "mod_id" to prop("mod_id"),
        "mod_name" to prop("mod_name"),
        "mod_version" to prop("mod_version"),
        "mod_license" to prop("mod_license"),
        "mod_authors" to prop("mod_authors"),
        "mod_description" to prop("mod_description"),
        "minecraft_version" to prop("minecraft_version"),
        "minecraft_version_range" to prop("minecraft_version_range"),
        "forge_version_range" to prop("forge_version_range"),
        "forge_loader_version_range" to prop("forge_loader_version_range", "[47,)"),
        "neoforge_version_range" to prop("neoforge_version_range", prop("forge_version_range")),
        "neoforge_loader_version_range" to prop("neoforge_loader_version_range", "[1,)"),
        "fabric_loader_version" to prop("fabric_loader_min_version"),
        "quilt_loader_version" to prop("quilt_loader_min_version"),
        "pack_format" to packFormat,
        "java_version" to prop("java_version", "17")
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "fabric.mod.json", "quilt.mod.json", "pack.mcmeta")) {
        expand(props)
    }
    from(licenseFile) {
        into("")
    }
}
