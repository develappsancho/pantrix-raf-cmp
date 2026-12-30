import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** The desktop app: a window round the shared code. */
class DesktopAppPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        applyFromCatalogue("kotlin-jvm")
        applyFromCatalogue("compose-multiplatform")
        applyFromCatalogue("compose-compiler")
        pluginManager.apply(QualityPlugin::class.java)

        extensions.configure<KotlinJvmProjectExtension> { jvmToolchain(JAVA) }
        dependencies {
            implementation(project(":app:shared"))
            implementation(catalogue.library("compose-ui"))
            // Main is the window's own thread.
            implementation(catalogue.library("kotlinx-coroutines-swing"))
        }
    }
}
