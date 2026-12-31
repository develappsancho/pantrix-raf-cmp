plugins {
    alias(libs.plugins.raf.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.pantrix.ui.components)
            implementation(projects.domain)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.coil.compose)
        }
        androidMain.dependencies {
            // The window's bars are reached through what it brings along.
            implementation(libs.androidx.activity.compose)
        }
    }
}
