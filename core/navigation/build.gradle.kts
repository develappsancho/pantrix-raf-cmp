plugins {
    alias(libs.plugins.raf.kmp.compose)
    id(libs.plugins.kotlin.serialization.get().pluginId)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.domain)
            api(libs.androidx.navigation3.runtime)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
