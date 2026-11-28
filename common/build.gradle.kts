plugins {
    id("rarecreeper.java-conventions")
    `java-library`
}

val mcTag = providers.gradleProperty("minecraft_version").orElse("standalone").get()
layout.buildDirectory.set(layout.projectDirectory.dir("build/$mcTag"))

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
