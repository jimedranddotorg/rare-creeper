import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    id("net.neoforged.moddev")
}

neoForge {
    enable {
        neoFormVersion = libs.versions.neoform.get()
        isDisableRecompilation = true
    }
    accessTransformers.from(layout.projectDirectory.file("src/main/resources/META-INF/accesstransformer.cfg"))
}

dependencies {
    compileOnly(variantOf(libs.forge.universal) { classifier("universal") }) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.forge.fmlcore) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.forge.javafmllanguage) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.forge.eventbus) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.forge.spi) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.forge.coremods) {
        exclude(group = "org.jspecify", module = "jspecify")
    }
    compileOnly(libs.nightconfig.core)
    compileOnly(libs.nightconfig.toml)
    compileOnly(project(":common"))
}

val archiveOps = extensions.extraProperties["rareCreeperArchiveOps"] as ArchiveOperations
val commonJarTask = project(":common").tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME)
val baseArchiveName = providers.gradleProperty("mod_id")
    .zip(providers.gradleProperty("minecraft_version")) { id, mc -> "$id-$mc-forge" }

val jarTask = tasks.named<Jar>(JavaPlugin.JAR_TASK_NAME) {
    archiveBaseName.set(baseArchiveName)
    archiveClassifier.set("")
    fromZipFile(archiveOps, commonJarTask.flatMap { it.archiveFile })
}

val remappedForgeElements = configurations.consumable("remappedForgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}

artifacts.add(remappedForgeElements.name, jarTask)
