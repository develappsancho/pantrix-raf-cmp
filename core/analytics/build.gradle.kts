plugins {
    alias(libs.plugins.raf.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.pantrix.kmp)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
