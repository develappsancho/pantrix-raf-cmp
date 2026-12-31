import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.raf.kmp.library)
}

kotlin {
    // Android has the same C from the app, whose build can compile it: that of shared code cannot.
    targets.withType<KotlinNativeTarget>().configureEach {
        compilations.named("main") {
            cinterops.create("rafPhoto") {
                definitionFile = file("src/c/raf_photo.def")
                includeDirs("src/c")
            }
        }
    }
}
