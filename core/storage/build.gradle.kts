plugins {
    alias(libs.plugins.raf.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.ksafe)
            api(libs.kotlinx.serialization.json)
        }
    }
}
