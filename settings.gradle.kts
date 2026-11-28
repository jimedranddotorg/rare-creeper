pluginManagement {
    repositories {
        gradlePluginPortal {
            content {
                excludeGroupByRegex("net\\.neoforged.*")
                excludeGroupByRegex("net\\.minecraftforge.*")
                excludeGroupByRegex("net\\.fabricmc.*")
                excludeGroup("fabric-loom")
                excludeGroup("legacy-looming")
                excludeGroupByRegex("net\\.legacyfabric.*")
            }
        }
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
            content {
                includeGroupByRegex("net\\.fabricmc.*")
                includeGroup("fabric-loom")
            }
        }
        maven {
            name = "LegacyFabric"
            url = uri("https://maven.legacyfabric.net/")
            content {
                includeGroupByRegex("net\\.legacyfabric.*")
                includeGroup("legacy-looming")
            }
        }
        maven {
            name = "GTNH"
            url = uri("https://nexus.gtnewhorizons.com/repository/public/")
            content {
                includeGroupByRegex("com\\.gtnewhorizons.*")
            }
        }
        maven {
            name = "MinecraftForge"
            url = uri("https://maven.minecraftforge.net/")
            content {
                includeGroupByRegex("net\\.minecraftforge.*")
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        maven {
            name = "GTNH"
            url = uri("https://nexus.gtnewhorizons.com/repository/public/")
            content {
                includeGroupByRegex("com\\.gtnewhorizons.*")
            }
        }
        maven {
            name = "MinecraftForge"
            url = uri("https://maven.minecraftforge.net/")
            content {
                includeGroupByRegex("net\\.minecraftforge.*")
                includeGroup("de.oceanlabs.mcp")
                includeGroup("cpw.mods")
            }
        }
        maven {
            name = "MojangLibraries"
            url = uri("https://libraries.minecraft.net/")
            content {
                includeGroupByRegex("com\\.mojang.*")
                includeGroupByRegex("net\\.minecraft.*")
                includeGroupByRegex("org\\.lwjgl.*")
                includeGroupByRegex("tv\\.twitch.*")
                includeGroupByRegex("com\\.paulscode.*")
            }
        }
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
            content {
                includeGroupByRegex("net\\.fabricmc.*")
            }
        }
        maven {
            name = "LegacyFabric"
            url = uri("https://maven.legacyfabric.net/")
            content {
                includeGroupByRegex("net\\.legacyfabric.*")
            }
        }
        maven {
            name = "Sponge"
            url = uri("https://repo.spongepowered.org/repository/maven-public/")
            content {
                includeGroupByRegex("org\\.spongepowered.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "rare-creeper"

includeBuild("build-logic")

include(":common")
include(":forge")
include(":fabric")
