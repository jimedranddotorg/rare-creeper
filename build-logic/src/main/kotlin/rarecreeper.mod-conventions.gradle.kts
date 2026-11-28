import org.gradle.api.plugins.JavaPlugin
import org.gradle.language.jvm.tasks.ProcessResources
import rarecreeper.ArchiveOpsBridge

plugins {
    id("rarecreeper.java-conventions")
}

extensions.extraProperties["rareCreeperArchiveOps"] =
    objects.newInstance<ArchiveOpsBridge>().archiveOperations

val mod_id: String by project
val mod_name: String by project
val mod_version: String by project
val mod_license: String by project
val mod_authors: String by project
val mod_description: String by project
val minecraft_version: String by project
val minecraft_version_range: String by project
val forge_version_range: String by project
val forge_loader_version_range: String by project
val neoforge_version_range: String by project
val neoforge_loader_version_range: String by project
val fabric_loader_min_version: String by project
val quilt_loader_min_version: String by project
val pack_format: String by project
val java_version: String by project

tasks.named<ProcessResources>(JavaPlugin.PROCESS_RESOURCES_TASK_NAME) {
    val props = mapOf(
        "mod_id" to mod_id,
        "mod_name" to mod_name,
        "mod_version" to mod_version,
        "mod_license" to mod_license,
        "mod_authors" to mod_authors,
        "mod_description" to mod_description,
        "minecraft_version" to minecraft_version,
        "minecraft_version_range" to minecraft_version_range,
        "forge_version_range" to forge_version_range,
        "forge_loader_version_range" to forge_loader_version_range,
        "neoforge_version_range" to neoforge_version_range,
        "neoforge_loader_version_range" to neoforge_loader_version_range,
        "fabric_loader_version" to fabric_loader_min_version,
        "quilt_loader_version" to quilt_loader_min_version,
        "pack_format" to pack_format,
        "java_version" to java_version
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "fabric.mod.json", "quilt.mod.json", "pack.mcmeta")) {
        expand(props)
    }
    from(rootProject.layout.projectDirectory.file("LICENSE")) {
        into("")
    }
}
