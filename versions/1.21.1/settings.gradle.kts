pluginManagement {
    repositories {
        gradlePluginPortal {
            content {
                excludeGroupByRegex("net\\.neoforged.*")
                excludeGroupByRegex("net\\.minecraftforge.*")
                excludeGroupByRegex("net\\.fabricmc.*")
                excludeGroup("fabric-loom")
                excludeGroupByRegex("org\\.quiltmc.*")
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
            name = "NeoForged"
            url = uri("https://maven.neoforged.net/releases")
            content {
                includeGroupByRegex("net\\.neoforged.*")
            }
        }
        maven {
            name = "MinecraftForge"
            url = uri("https://maven.minecraftforge.net/")
            content {
                includeGroupByRegex("net\\.minecraftforge.*")
            }
        }
        maven {
            name = "Quilt"
            url = uri("https://maven.quiltmc.org/repository/release")
            content {
                includeGroupByRegex("org\\.quiltmc.*")
            }
        }
    }
}

plugins {
    id("net.neoforged.moddev.repositories") version "2.0.149"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        maven {
            name = "NeoForged"
            url = uri("https://maven.neoforged.net/releases/")
            content {
                includeGroupByRegex("net\\.neoforged.*")
                includeGroup("de.oceanlabs.mcp")
            }
        }
        maven {
            name = "NeoForgedMojangMeta"
            url = uri("https://maven.neoforged.net/mojang-meta/")
            content {
                includeGroup("net.neoforged")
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
            name = "Quilt"
            url = uri("https://maven.quiltmc.org/repository/release")
            content {
                includeGroupByRegex("org\\.quiltmc.*")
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

includeBuild("../../build-logic")

include(":common")
project(":common").projectDir = file("../../common")
include(":forge")
include(":neoforge")
include(":fabric")
include(":quilt")
