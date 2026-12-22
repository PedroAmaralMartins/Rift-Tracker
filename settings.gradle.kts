pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Biblioteca de design system criada por Veronezzi, publicada via JitPack.
        // Necessária para resolver: com.github.veronezzi:rift-tracker-design-system
        maven(url = "https://jitpack.io")
    }
}

rootProject.name = "Rift Tracker"
include(":app")
