import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask
import java.io.File

/**
 * What every module's code is held to: ktlint by `.editorconfig`, detekt by `config/detekt/detekt.yml` with Pantrix
 * UI's rules for an app, and Kover's count of what the tests reach.
 */
class QualityPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        applyFromCatalogue("kotlinter")
        applyFromCatalogue("detekt")
        applyFromCatalogue("kover")

        extensions.configure<DetektExtension> {
            buildUponDefaultConfig = true
            config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
            basePath = rootProject.projectDir.absolutePath
            parallel = true
            // Every platform's sources at once, in the one task `detekt`.
            source.setFrom(layout.projectDirectory.dir("src"))
        }
        dependencies {
            add("detektPlugins", catalogue.library("pantrix-ui-detektRules"))
        }

        // What is made by a tool is no one's to put right.
        val built = "${File.separator}build${File.separator}"
        tasks.withType<Detekt>().configureEach { exclude { it.file.absolutePath.contains(built) } }
        tasks.withType<ConfigurableKtLintTask>().configureEach { exclude { it.file.absolutePath.contains(built) } }

        extensions.configure<KoverProjectExtension> {
            reports.filters.excludes {
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
                classes(
                    "*.generated.resources.*",
                    "*ComposableSingletons*",
                    "*PreviewsKt",
                    "*PreviewsKt\$*",
                    "*Sample*"
                )
            }
        }
    }
}
