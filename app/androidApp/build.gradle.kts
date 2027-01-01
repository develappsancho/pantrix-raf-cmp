import java.util.Properties

plugins {
    alias(libs.plugins.raf.app.android)
    alias(libs.plugins.pantrix.gradle)
}

/** What is this computer's alone: `local.properties`, which git ignores. */
val local = Properties().apply {
    providers.fileContents(isolated.rootProject.projectDirectory.file("local.properties")).asText.orNull
        ?.let { load(it.reader()) }
}

/** The Pantrix server the app is built for, as the device sees it, or nothing. */
val pantrixUrl: String = local.getProperty("raf.pantrix.url").orEmpty().trim()

android {
    ndkVersion = libs.versions.android.ndk.get()

    defaultConfig {
        applicationId = "com.pantrixapp.raf.cmp"
        versionCode = rafBuild.get()
        versionName = rafVersion.get()
        buildConfigField("String", "PANTRIX_URL", "\"$pantrixUrl\"")
        buildConfigField("String", "PANTRIX_KEY", "\"${local.getProperty("raf.pantrix.key").orEmpty().trim()}\"")
    }
    buildFeatures { buildConfig = true }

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
        // The release as it is handed out, for an emulator: it may speak to this computer without HTTPS, and is signed
        // with the key every developer has.
        create("rehearsal") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    sourceSets.getByName("rehearsal") {
        manifest.srcFile("src/debug/AndroidManifest.xml")
        res.directories += "src/debug/res"
    }
}

// Tells Pantrix Console what the names in a shrunk app were, so that its crashes can be read. The key is a CI's and is in
// its environment alone. Without it nothing is sent and the app is built all the same.
pantrix {
    // The computer that builds is not where an emulator sees it.
    apiUrl = providers.environmentVariable("PANTRIX_API_URL").orElse(pantrixUrl.replace("10.0.2.2", "localhost"))
    apiKey = providers.environmentVariable("PANTRIX_CI_KEY")
}
