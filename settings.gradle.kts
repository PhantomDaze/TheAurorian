pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.minecraftforge.net")
        maven("https://maven.parchmentmc.org")
        maven("https://repo.spongepowered.org/repository/maven-public/")
    }
    plugins {
        id("net.neoforged.moddev") version "2.0.143"
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
    id("dev.kikugie.stonecutter") version "0.6.2"
}

stonecutter {
    kotlinController = true
    centralScript = "build.gradle"
    shared {
        vers("1.19.2", "1.19.2")
        vers("1.20.1", "1.20.1")
        vers("1.21.1", "1.21.1")
    }
    create(rootProject)
}

rootProject.name = "theaurorian"
