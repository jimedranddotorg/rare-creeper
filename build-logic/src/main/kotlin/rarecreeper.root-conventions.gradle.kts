import org.gradle.api.attributes.Usage
import org.gradle.language.base.plugins.LifecycleBasePlugin

plugins {
    base
}

val forgeReleaseInput = configurations.dependencyScope("forgeReleaseInput")
val fabricReleaseInput = configurations.dependencyScope("fabricReleaseInput")
val quiltReleaseInput = configurations.dependencyScope("quiltReleaseInput")
val neoforgeReleaseInput = configurations.dependencyScope("neoforgeReleaseInput")

val forgeReleaseArchive = configurations.resolvable("forgeReleaseArchive") {
    extendsFrom(forgeReleaseInput.get())
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-forge-jar"))
    }
}
val neoforgeReleaseArchive = configurations.resolvable("neoforgeReleaseArchive") {
    extendsFrom(neoforgeReleaseInput.get())
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-neoforge-jar"))
    }
}
val fabricReleaseArchive = configurations.resolvable("fabricReleaseArchive") {
    extendsFrom(fabricReleaseInput.get())
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-fabric-jar"))
    }
}
val quiltReleaseArchive = configurations.resolvable("quiltReleaseArchive") {
    extendsFrom(quiltReleaseInput.get())
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named("rare-creeper-quilt-jar"))
    }
}

dependencies {
    add(forgeReleaseInput.name, project(":forge"))
    add(neoforgeReleaseInput.name, project(":neoforge"))
    add(fabricReleaseInput.name, project(":fabric"))
    add(quiltReleaseInput.name, project(":quilt"))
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
    val changelogPath = providers.gradleProperty("rare_creeper_root_prefix")
        .orElse("")
        .map { prefix -> "${prefix}CHANGELOG.md" }
    val changelogFile = layout.projectDirectory.file(changelogPath)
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
        val lines = changelogFile.get().asFile.readLines(Charsets.UTF_8)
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
