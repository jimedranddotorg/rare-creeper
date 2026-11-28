import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName.set(
        providers.gradleProperty("mod_id")
            .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-fabric" }
    )
}

dependencies {
    minecraft(libs.minecraft.client)
    implementation(libs.fabric.loader)
    compileOnly(project(":common"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations
val commonJarTask = project(":common").tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME)

val jarTask = tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveClassifier.set("")
    fromZipFile(archiveOps, commonJarTask.flatMap { it.archiveFile })
}

val remappedFabricElements = configurations.consumable("remappedFabricElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-fabric-jar"))
    }
}

artifacts.add(remappedFabricElements.name, jarTask)
