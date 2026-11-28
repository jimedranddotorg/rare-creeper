import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    alias(libs.plugins.moddev)
}

val modId = providers.gradleProperty("mod_id").get()

neoForge {
    enable {
        version = libs.versions.neoforge.get()
        isDisableRecompilation = true
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    compileOnly(project(":common"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations
val commonJarTask = project(":common").tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME)

val jarTask = tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveBaseName.set(
        providers.gradleProperty("mod_id")
            .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-neoforge" }
    )
    archiveClassifier.set("")
    fromZipFile(archiveOps, commonJarTask.flatMap { it.archiveFile })
}

val releaseNeoforgeElements = configurations.consumable("releaseNeoforgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-neoforge-jar"))
    }
}

artifacts.add(releaseNeoforgeElements.name, jarTask)
