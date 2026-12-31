// The shop's server is a build of its own: it shares no module, no plugin and no version with the app beside it. It can
// be built from this folder alone, which is all that Docker is given.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "backend"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include(":app")
