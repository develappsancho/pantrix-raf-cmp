plugins {
    alias(libs.plugins.raf.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // The day a review was written on, by the device's clock.
            implementation(libs.kotlinx.datetime)
        }
    }
}
