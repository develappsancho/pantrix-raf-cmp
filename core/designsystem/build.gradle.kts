plugins {
    alias(libs.plugins.raf.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.pantrix.ui.components)
            implementation(projects.domain)
            implementation(libs.coil.compose)
        }
    }
}
