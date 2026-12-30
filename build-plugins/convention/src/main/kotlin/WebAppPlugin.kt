import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** The web app: a page round the shared code, in Wasm and in JS. */
class WebAppPlugin : Plugin<Project> {
    @OptIn(ExperimentalWasmDsl::class)
    override fun apply(target: Project): Unit = with(target) {
        applyFromCatalogue("kotlin-multiplatform")
        applyFromCatalogue("compose-multiplatform")
        applyFromCatalogue("compose-compiler")
        pluginManager.apply(QualityPlugin::class.java)

        extensions.configure<KotlinMultiplatformExtension> {
            js {
                browser { commonWebpackConfig { devServer = devServer?.copy(port = JS_PORT, open = false) } }
                binaries.executable()
            }
            wasmJs {
                browser { commonWebpackConfig { devServer = devServer?.copy(port = WASM_PORT, open = false) } }
                binaries.executable()
            }
            sourceSets.getByName("commonMain").dependencies {
                implementation(project(":app:shared"))
                implementation(catalogue.library("compose-ui"))
            }
        }
    }

    private companion object {
        /** Where the page is while it is developed. The backend lets both in. */
        const val WASM_PORT = 8191
        const val JS_PORT = 8192
    }
}
