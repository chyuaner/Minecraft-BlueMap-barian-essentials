pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.minecraftforge.net/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "BlueMap-barian-essentials"

include("bluemap-barianessentials-core")
include("bluemap-barianessentials-neoforge")
include("bluemap-barianessentials-forge")
