import net.neoforged.moddevgradle.dsl.ModDevExtension
import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    id("net.neoforged.moddev")
}

val mod_id: String by project

neoForge {
    enable {
        version = libs.versions.neoforge.get()
        isDisableRecompilation = true
    }

    mods {
        create(mod_id) {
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

val releaseNeoforgeElements by configurations.consumable("releaseNeoforgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-neoforge-jar"))
    }
}

artifacts.add(releaseNeoforgeElements.name, jarTask)
