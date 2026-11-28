plugins {
    java
}

val javaTarget = providers.gradleProperty("java_version").map(String::toInt).orElse(21)

java {
    toolchain {
        languageVersion.set(javaTarget.map(JavaLanguageVersion::of))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaTarget)
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing"))
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
