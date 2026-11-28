import net.neoforged.moddevgradle.legacyforge.tasks.RemapJar
import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    alias(libs.plugins.moddev.legacyforge)
}

val modId = providers.gradleProperty("mod_id").get()

legacyForge {
    enable {
        forgeVersion = libs.versions.forge.get()
        isDisableRecompilation = true
        isObfuscateJar = true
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
val baseArchiveName = providers.gradleProperty("mod_id")
    .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-forge" }

tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveBaseName.set(baseArchiveName)
    archiveClassifier.set("dev")
    fromZipFile(archiveOps, commonJarTask.flatMap { it.archiveFile })
}

val reobfJarTask = tasks.named<RemapJar>("reobfJar") {
    archiveBaseName.set(baseArchiveName)
    archiveClassifier.set("")
}

val remappedForgeElements = configurations.consumable("remappedForgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}

artifacts.add(remappedForgeElements.name, reobfJarTask)
