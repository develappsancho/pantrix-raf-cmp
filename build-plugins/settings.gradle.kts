rootProject.name = "build-plugins"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        // Pantrix's plugin, as in the project's own settings.
        mavenLocal { mavenContent { includeGroupAndSubgroups("com.pantrix") } }
        maven("https://maven.pantrixapp.com") { mavenContent { includeGroupAndSubgroups("com.pantrix") } }
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
}

include(":convention")
