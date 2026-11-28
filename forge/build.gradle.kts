import org.gradle.api.attributes.Usage
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.bundling.Jar
import rarecreeper.fromZipFile

plugins {
    id("rarecreeper.mod-conventions")
    alias(libs.plugins.retrofuturagradle)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(8))
    }
}

minecraft {
    mcVersion.set("1.12.2")
    mcpMappingChannel.set("stable")
    mcpMappingVersion.set(libs.versions.forge.mcp.mappings.get())
}

tasks.deobfuscateMergedJarToSrg.configure {
    accessTransformerFiles.from(layout.projectDirectory.file("src/main/resources/META-INF/rare_creeper_at.cfg"))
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
    manifest {
        attributes("FMLAT" to "rare_creeper_at.cfg")
    }
}

val reobfJarTask = tasks.named<Jar>("reobfJar") {
    archiveBaseName.set(baseArchiveName)
    archiveClassifier.set("")
}

val remappedForgeElements = configurations.consumable("remappedForgeElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}

artifacts.add(remappedForgeElements.name, reobfJarTask)
