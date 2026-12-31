import org.gradle.api.Project
import org.gradle.api.provider.Provider

/** The version a person is told: `0.1.0`. */
val Project.rafVersion: Provider<String> get() = versionFact("RAF_VERSION")

/** The number of the build, which a shop of apps tells two of them apart by. */
val Project.rafBuild: Provider<Int> get() = versionFact("RAF_BUILD").map { it.toInt() }

/** A line of `app/version.xcconfig`, the one place both Gradle and Xcode read the version from. */
private fun Project.versionFact(name: String): Provider<String> =
    providers.fileContents(isolated.rootProject.projectDirectory.file("app/version.xcconfig")).asText.map { text ->
        val line = Regex("^$name *= *(\\S+)$", RegexOption.MULTILINE).find(text)
        requireNotNull(line) { "app/version.xcconfig has no $name" }.groupValues[1]
    }
