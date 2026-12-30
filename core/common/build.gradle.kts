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
            // The platform's way back leads through the steps of a page.
            implementation(libs.androidx.navigationevent.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
    }
}
