plugins {
    alias(libs.plugins.raf.app.web)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.domain)
        }
    }
}
