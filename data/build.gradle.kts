plugins {
    // It draws nothing: Compose's resources hold the files Raf's three projects share, on each platform.
    alias(libs.plugins.raf.kmp.compose)
    id(libs.plugins.kotlin.serialization.get().pluginId)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain)
            api(projects.core.network)
            api(projects.core.storage)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
        }
    }
}
