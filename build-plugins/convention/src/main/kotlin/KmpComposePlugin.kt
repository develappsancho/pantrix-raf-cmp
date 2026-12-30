import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest
import org.jetbrains.kotlin.gradle.targets.js.testing.karma.KotlinKarma

/** A module of shared code that draws. */
class KmpComposePlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply(KmpLibraryPlugin::class.java)
        applyFromCatalogue("compose-multiplatform")
        applyFromCatalogue("compose-compiler")

        extensions.configure<KotlinMultiplatformExtension> {
            // Without them the fonts and the shared files are not in the Android app.
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
                androidResources.enable = true
            }
            configureWebTests()
            sourceSets.getByName("commonMain").dependencies {
                api(catalogue.library("compose-runtime"))
                api(catalogue.library("compose-ui"))
                api(catalogue.library("compose-foundation"))
                implementation(catalogue.library("compose-components-resources"))
                implementation(catalogue.library("compose-ui-tooling-preview"))
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(catalogue.library("compose-ui-test"))
                implementation(catalogue.library("pantrix-ui-testing"))
            }
        }
        val resources = "$ROOT_PACKAGE${path.replace(':', '.')}.generated.resources"
        (extensions.getByType(ComposeExtension::class.java) as ExtensionAware)
            .extensions.configure<ResourcesExtension> { packageOfResClass = resources }
        dependencies {
            // What draws the previews in Android Studio. No app has it.
            add("androidRuntimeClasspath", catalogue.library("compose-ui-tooling"))
        }
        giveBrowserTestsTime()
    }

    /** In a browser a test that draws runs only where the target is built as an executable. */
    @OptIn(ExperimentalWasmDsl::class)
    private fun KotlinMultiplatformExtension.configureWebTests() {
        js { binaries.executable() }
        wasmJs { binaries.executable() }
    }

    /** The first test of a page waits for Skia to load, longer than Karma's two seconds. */
    private fun Project.giveBrowserTestsTime() {
        val configs = rootProject.layout.projectDirectory.dir("config/karma")
        tasks.withType<KotlinJsTest>().configureEach {
            val config = when (compilation.target.platformType) {
                KotlinPlatformType.js -> configs.dir("js").asFile
                KotlinPlatformType.wasm -> configs.dir("wasm").asFile
                else -> return@configureEach
            }
            inputs.dir(config).withPropertyName("karmaConfig")
            (testFramework as? KotlinKarma)?.useConfigDirectory(config)
            onTestFrameworkSet { (this as? KotlinKarma)?.useConfigDirectory(config) }
        }
    }
}
