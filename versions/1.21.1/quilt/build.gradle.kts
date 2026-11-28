import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFiles

plugins {
    id("rarecreeper.mod-conventions")
}

val remappedFabricInput by configurations.dependencyScope("remappedFabricInput")
val remappedFabricArchive by configurations.resolvable("remappedFabricArchive") {
    extendsFrom(remappedFabricInput)
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-fabric-jar"))
    }
}

dependencies {
    remappedFabricInput(project(":fabric"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations

val jarTask = tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveBaseName.set(
        providers.gradleProperty("mod_id")
            .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-quilt" }
    )
    archiveClassifier.set("")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    fromZipFiles(
        archiveOps,
        remappedFabricArchive.elements,
        listOf("fabric.mod.json", "pack.mcmeta", "LICENSE", "META-INF/MANIFEST.MF")
    )
}

val releaseQuiltElements by configurations.consumable("releaseQuiltElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-quilt-jar"))
    }
}

artifacts.add(releaseQuiltElements.name, jarTask)
