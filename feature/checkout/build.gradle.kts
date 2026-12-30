plugins {
    alias(libs.plugins.raf.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // The platform's way back leads through the steps.
            implementation(libs.androidx.navigationevent.compose)
        }
    }
}
