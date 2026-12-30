import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** A module of shared code, for Android, iOS, the desktop and the web (Wasm and JS), with what its tests need. */
class KmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        applyFromCatalogue("kotlin-multiplatform")
        applyFromCatalogue("android-kmpLibrary")
        applyFromCatalogue("mokkery")
        pluginManager.apply(QualityPlugin::class.java)

        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(JAVA)
            configureTargets(target)
            sourceSets.getByName("commonTest").dependencies {
                implementation(catalogue.library("kotlin-test"))
                implementation(catalogue.library("kotlinx-coroutines-test"))
                implementation(catalogue.library("turbine"))
            }
        }
        refreshStructureMetadata()
    }

    @OptIn(ExperimentalWasmDsl::class, ExperimentalKotlinGradlePluginApi::class)
    private fun KotlinMultiplatformExtension.configureTargets(project: Project) {
        val libs = project.catalogue
        (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            namespace = ROOT_PACKAGE + project.path.replace(':', '.')
            compileSdk {
                version = release(libs.number("android-compileSdk")) {
                    minorApiLevel = libs.number("android-compileSdkMinor")
                }
            }
            minSdk = libs.number("android-minSdk")
        }
        iosArm64()
        iosSimulatorArm64()
        jvm()
        js { browser() }
        wasmJs { browser() }
        applyDefaultHierarchyTemplate {
            common {
                // Everything but Android, whose pictures are Skia's.
                group("skiko") {
                    withJvm()
                    group("ios") { withIos() }
                    group("web") {
                        withJs()
                        withWasmJs()
                    }
                }
            }
        }
    }

    /** Kotlin's plugin holds what this task writes for up to date after a source set was added, and it is not. */
    private fun Project.refreshStructureMetadata() {
        tasks.named { it == "generateProjectStructureMetadata" }.configureEach { outputs.upToDateWhen { false } }
    }
}
