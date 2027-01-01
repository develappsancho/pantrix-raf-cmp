enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "RafCmp"

@Suppress("UnstableApiUsage")
pluginManagement {
    includeBuild("build-plugins")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        // Pantrix's plugin, which tells the console what a shrunk app's names were. `-local` is of this computer alone.
        // So is the one that takes the desktop app through the flows of app/maestro.
        mavenLocal {
            mavenContent {
                includeGroupAndSubgroups("com.pantrix")
                includeGroupAndSubgroups("com.developersancho")
            }
        }
        maven("https://maven.pantrixapp.com") { mavenContent { includeGroupAndSubgroups("com.pantrix") } }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        // Pantrix UI. GitHub asks for a token even to read a package: GitHubPackagesUsername and GitHubPackagesPassword
        // (one with read:packages) stand in ~/.gradle/gradle.properties, never in the project.
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/develappsancho/pantrix-ui-cmp-package")
            credentials(PasswordCredentials::class)
            mavenContent { includeGroup("com.pantrixui") }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        // Pantrix's SDK. A version that ends in `-local` is of this computer alone, out of the SDK's own repository.
        mavenLocal { mavenContent { includeGroup("com.pantrix.analytics") } }
        maven("https://maven.pantrixapp.com") { mavenContent { includeGroup("com.pantrix.analytics") } }
        mavenCentral()
    }
}

// The shop's server: a build of its own, which shares nothing with the app. The two speak over HTTP alone. It is here so
// that one IDE window has both, and `./gradlew :backend:app:bootRun` runs it.
includeBuild("backend")

include(":app:shared")
include(":app:androidApp")
include(":app:desktopApp")
include(":app:webApp")
include(":domain")
include(":data")
include(":core:analytics")
include(":core:common")
include(":core:designsystem")
include(":core:navigation")
include(":core:network")
include(":core:photo")
include(":core:storage")
include(":core:testing")
include(":feature:account")
include(":feature:cart")
include(":feature:catalog")
include(":feature:checkout")
include(":feature:discover")
include(":feature:orders")
include(":feature:product")
include(":feature:search")
include(":feature:signin")
include(":feature:stockroom")
