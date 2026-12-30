import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

/** `gradle/libs.versions.toml`, for the plugins' own code. */
internal val Project.catalogue: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/** A library by its name in the catalogue. */
internal fun VersionCatalog.library(name: String): Provider<MinimalExternalModuleDependency> = findLibrary(name).get()

internal fun VersionCatalog.number(name: String): Int = findVersion(name).get().requiredVersion.toInt()

/** Applies a plugin by its name in the catalogue. */
internal fun Project.applyFromCatalogue(plugin: String) {
    pluginManager.apply(catalogue.findPlugin(plugin).get().get().pluginId)
}

internal fun DependencyHandler.implementation(dependency: Any) {
    add("implementation", dependency)
}

/** The Java everything is compiled for and run on. */
internal const val JAVA = 21

/** What the packages of the modules begin with. */
internal const val ROOT_PACKAGE = "com.pantrixapp.raf"
