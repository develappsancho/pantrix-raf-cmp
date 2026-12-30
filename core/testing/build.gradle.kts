plugins {
    alias(libs.plugins.raf.kmp.compose)
}

// What the other modules' tests are written with. Nothing of the app sees it.
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.domain)
            api(libs.kotlinx.coroutines.test)
            api(libs.compose.ui.test)
            api(libs.pantrix.ui.testing)
            implementation(projects.core.common)
            implementation(projects.core.designsystem)
        }
        jvmMain.dependencies {
            implementation(libs.roborazzi.composeDesktop)
        }
    }
}
