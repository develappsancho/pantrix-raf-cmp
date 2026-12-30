import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * A screen or a flow of the shop. It sees the domain and the core, and never another feature: the app alone puts them
 * beside one another. A module that names another feature is stopped here.
 */
class KmpFeaturePlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply(KmpComposePlugin::class.java)
        keepPictures()

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                implementation(project(":domain"))
                implementation(project(":core:common"))
                implementation(project(":core:designsystem"))
                implementation(project(":core:analytics"))
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(project(":core:testing"))
            }
        }

        configurations.configureEach {
            withDependencies {
                filterIsInstance<ProjectDependency>().forEach { other ->
                    check(!other.path.startsWith(":feature:") || other.path == path) {
                        "$path sees ${other.path}: a feature sees the domain and the core alone."
                    }
                }
            }
        }
    }
}

/**
 * Keeps a picture of every screen in the module's `screenshots`, drawn on the desktop: `./gradlew recordRoborazziJvm`
 * keeps them anew, `verifyRoborazziJvm` lays each screen beside the one that is kept.
 */
@OptIn(ExperimentalRoborazziApi::class)
internal fun Project.keepPictures() {
    applyFromCatalogue("roborazzi")
    extensions.configure<RoborazziExtension> {
        outputDir.set(layout.projectDirectory.dir("screenshots"))
        separateOutputDirs.set(true)
    }
    tasks.withType<Test>().configureEach {
        systemProperty("roborazzi.record.filePathStrategy", "relativePathFromRoborazziContextOutputDirectory")
    }
}
