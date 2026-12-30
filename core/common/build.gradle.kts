plugins {
    alias(libs.plugins.raf.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // What a use case ends in, which `load` puts into a screen's state.
            api(projects.domain)
            api(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
