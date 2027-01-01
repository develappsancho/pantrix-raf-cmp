import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.util.Properties

/** The Pantrix server an app is built for, as an Android device sees it, or nothing. */
val Project.pantrixUrl: Provider<String> get() = localFact("raf.pantrix.url")

/** The same server as this computer sees it: an emulator has the computer it runs on at an address of its own. */
val Project.pantrixUrlHere: Provider<String> get() = pantrixUrl.map { it.replace("10.0.2.2", "localhost") }

/** The SDK key of the project there, or nothing. */
val Project.pantrixKey: Provider<String> get() = localFact("raf.pantrix.key")

/** A line of `local.properties`, which is this computer's alone: git ignores it. Empty where there is none. */
private fun Project.localFact(name: String): Provider<String> =
    providers.fileContents(isolated.rootProject.projectDirectory.file("local.properties")).asText
        .map { text -> Properties().apply { load(text.reader()) }.getProperty(name).orEmpty().trim() }
        .orElse("")
