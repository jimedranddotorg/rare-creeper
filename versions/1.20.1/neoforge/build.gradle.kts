import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFiles

plugins {
    id("rarecreeper.mod-conventions")
}

val remappedForgeInput = configurations.dependencyScope("remappedForgeInput")
val remappedForgeArchive = configurations.resolvable("remappedForgeArchive") {
    extendsFrom(remappedForgeInput.get())
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}

dependencies {
    add(remappedForgeInput.name, project(":forge"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations

val jarTask = tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveBaseName.set(
        providers.gradleProperty("mod_id")
            .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-neoforge" }
    )
    archiveClassifier.set("")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    fromZipFiles(archiveOps, remappedForgeArchive.flatMap { it.elements })
}

val releaseNeoforgeElements = configurations.consumable("releaseNeoforgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-neoforge-jar"))
    }
}

artifacts.add(releaseNeoforgeElements.name, jarTask)
