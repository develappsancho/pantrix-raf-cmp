import org.gradle.plugin.use.PluginDependency
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask

plugins {
    `kotlin-dsl`
    // A build cannot apply the plugins it builds, so this one's own sources are linted by hand.
    alias(libs.plugins.kotlinter)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

java {
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<ConfigurableKtLintTask>().configureEach {
    val built = "${File.separator}build${File.separator}"
    exclude { it.file.absolutePath.contains(built) }
}

fun marker(plugin: Provider<PluginDependency>): Provider<String> =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }

dependencies {
    implementation(marker(libs.plugins.android.application))
    implementation(marker(libs.plugins.android.kmpLibrary))
    implementation(marker(libs.plugins.compose.compiler))
    implementation(marker(libs.plugins.compose.multiplatform))
    implementation(marker(libs.plugins.detekt))
    implementation(marker(libs.plugins.kotlin.jvm))
    implementation(marker(libs.plugins.kotlin.multiplatform))
    implementation(marker(libs.plugins.kotlin.serialization))
    implementation(marker(libs.plugins.kotlinter))
    implementation(marker(libs.plugins.kover))
    implementation(marker(libs.plugins.mokkery))
    implementation(marker(libs.plugins.pantrix.gradle))
    implementation(marker(libs.plugins.roborazzi))
}

gradlePlugin {
    plugins {
        fun raf(id: String, type: String) = register(type) {
            this.id = "raf.$id"
            implementationClass = type
        }
        raf("app.android", "AndroidAppPlugin")
        raf("app.desktop", "DesktopAppPlugin")
        raf("app.shared", "SharedAppPlugin")
        raf("app.web", "WebAppPlugin")
        raf("kmp.compose", "KmpComposePlugin")
        raf("kmp.feature", "KmpFeaturePlugin")
        raf("kmp.library", "KmpLibraryPlugin")
    }
}
