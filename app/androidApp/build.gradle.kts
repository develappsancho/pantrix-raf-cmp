plugins {
    alias(libs.plugins.raf.app.android)
}

android {
    defaultConfig {
        applicationId = "com.pantrixapp.raf.cmp"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}
