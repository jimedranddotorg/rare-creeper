plugins {
    id("rarecreeper.java-conventions")
    `java-library`
}

val mcBuildDir = providers.gradleProperty("minecraft_version")
    .orElse("standalone")
    .map { "build/$it" }
layout.buildDirectory.set(layout.projectDirectory.dir(mcBuildDir))

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
