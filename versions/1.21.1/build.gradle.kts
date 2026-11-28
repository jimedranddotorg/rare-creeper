import org.gradle.api.attributes.Usage
import org.gradle.language.base.plugins.LifecycleBasePlugin

plugins {
    base
}

val forgeReleaseInput by configurations.dependencyScope("forgeReleaseInput")
val neoforgeReleaseInput by configurations.dependencyScope("neoforgeReleaseInput")
val fabricReleaseInput by configurations.dependencyScope("fabricReleaseInput")
val quiltReleaseInput by configurations.dependencyScope("quiltReleaseInput")

val forgeReleaseArchive by configurations.resolvable("forgeReleaseArchive") {
    extendsFrom(forgeReleaseInput)
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}
val neoforgeReleaseArchive by configurations.resolvable("neoforgeReleaseArchive") {
    extendsFrom(neoforgeReleaseInput)
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-neoforge-jar"))
    }
}
val fabricReleaseArchive by configurations.resolvable("fabricReleaseArchive") {
    extendsFrom(fabricReleaseInput)
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-fabric-jar"))
    }
}
val quiltReleaseArchive by configurations.resolvable("quiltReleaseArchive") {
    extendsFrom(quiltReleaseInput)
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-quilt-jar"))
    }
}

dependencies {
    forgeReleaseInput(project(":forge"))
    neoforgeReleaseInput(project(":neoforge"))
    fabricReleaseInput(project(":fabric"))
    quiltReleaseInput(project(":quilt"))
}

tasks.register<Copy>("collectReleaseJars") {
    group = "distribution"
    description = "Collects standalone loader JARs into build/release for verification."
    from(
        forgeReleaseArchive,
        neoforgeReleaseArchive,
        fabricReleaseArchive,
        quiltReleaseArchive
    )
    into(layout.buildDirectory.dir("release"))
}

tasks.register("verifyReleaseVersion") {
    group = "verification"
    description = "Validates release tag version against mod_version and CHANGELOG.md."
    val modVersionProp = providers.gradleProperty("mod_version")
    val releaseModVersionProp = providers.gradleProperty("releaseModVersion")
    val localChangelog = layout.projectDirectory.file("CHANGELOG.md")
    val changelogFile = if (localChangelog.asFile.exists()) localChangelog else layout.projectDirectory.file("../../CHANGELOG.md")
    inputs.file(changelogFile).withPathSensitivity(PathSensitivity.NONE)
    inputs.property("modVersion", modVersionProp)
    inputs.property("releaseModVersion", releaseModVersionProp.orElse(""))
    doLast {
        val modVer = modVersionProp.get()
        val tagVer = releaseModVersionProp.orNull
            ?: error("Pass -PreleaseModVersion=<version from v<version> tag>")
        check(tagVer == modVer) {
            "Tag version $tagVer does not match mod_version=$modVer"
        }
        val lines = changelogFile.asFile.readLines(Charsets.UTF_8)
        val heading = "## [$tagVer]"
        val start = lines.indexOfFirst { it == heading || it.startsWith("$heading ") }
        check(start >= 0) { "CHANGELOG.md is missing heading: $heading" }
        val body = lines.drop(start + 1)
            .takeWhile { !it.startsWith("## [") }
            .joinToString("\n")
            .trim()
        check(body.isNotBlank()) { "CHANGELOG.md section is empty: $heading" }
    }
}

tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
    dependsOn(
        ":common:${LifecycleBasePlugin.CHECK_TASK_NAME}",
        ":forge:${LifecycleBasePlugin.CHECK_TASK_NAME}",
        ":neoforge:${LifecycleBasePlugin.CHECK_TASK_NAME}",
        ":fabric:${LifecycleBasePlugin.CHECK_TASK_NAME}",
        ":quilt:${LifecycleBasePlugin.CHECK_TASK_NAME}"
    )
}
