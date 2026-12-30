plugins {
    alias(libs.plugins.raf.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Flow, which a repository tells its changes by.
            api(libs.kotlinx.coroutines.core)
        }
    }
}
