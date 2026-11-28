import net.fabricmc.loom.task.RemapJarTask
import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.legacy.looming)
}

base {
    archivesName.set(
        providers.gradleProperty("mod_id")
            .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-fabric" }
    )
}

val mcVersion = providers.gradleProperty("minecraft_version").get()
val yarnBuild = providers.gradleProperty("yarn_build").get()

dependencies {
    minecraft(libs.minecraft.client)
    mappings(legacy.yarn(mcVersion, yarnBuild))
    modImplementation(libs.fabric.loader)
    compileOnly(project(":common"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations
val commonJarTask = project(":common").tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME)

tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    fromZipFile(archiveOps, commonJarTask.flatMap { it.archiveFile })
}

val remapJarTask = tasks.named<RemapJarTask>("remapJar") {
    archiveClassifier.set("")
}

val remappedFabricElements = configurations.consumable("remappedFabricElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-fabric-jar"))
    }
}

artifacts.add(remappedFabricElements.name, remapJarTask)
