plugins {
    alias(libs.plugins.raf.app.android)
}

android {
    ndkVersion = libs.versions.android.ndk.get()

    defaultConfig {
        applicationId = "com.pantrixapp.raf.cmp"
        versionCode = 1
        versionName = providers.gradleProperty("raf.version").get()
    }

    // The one function in C of core/photo: the build of a module of shared code compiles none for Android.
    externalNativeBuild {
        cmake {
            path = file("../../core/photo/src/c/CMakeLists.txt")
            version = libs.versions.android.cmake.get()
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}
