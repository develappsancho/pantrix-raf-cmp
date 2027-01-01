import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/** The code of the app the four platforms share, and for iOS the framework `RafApp` it is imported as. */
class SharedAppPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply(KmpComposePlugin::class.java)
        keepPictures()

        val facts = tasks.register<WriteBuildFactsTask>("writeBuildFacts") {
            server.set(providers.gradleProperty("raf.server").orElse(""))
            version.set(rafVersion)
            build.set(rafBuild)
            folder.set(layout.buildDirectory.dir("generated/buildFacts/commonMain/kotlin"))
        }
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").kotlin.srcDir(facts.flatMap { it.folder })
            targets.withType<KotlinNativeTarget>().configureEach {
                binaries.framework {
                    baseName = "RafApp"
                    isStatic = true
                    binaryOption("bundleId", "$ROOT_PACKAGE.cmp.shared")
                }
            }
        }
    }
}

/**
 * Writes what the app knows of its build: its version and its number, and the address of the shop's server, `-Praf.server=https://…`
 * or in `gradle.properties`. Left out, the app asks the backend of the computer it is built on.
 */
@CacheableTask
abstract class WriteBuildFactsTask : DefaultTask() {
    @get:Input
    abstract val server: Property<String>

    @get:Input
    abstract val version: Property<String>

    @get:Input
    abstract val build: Property<Int>

    @get:OutputDirectory
    abstract val folder: DirectoryProperty

    @TaskAction
    fun write() {
        val address = server.get()
        require(address.isEmpty() || Regex("https?://[^\"$\\\\\\s]+").matches(address)) {
            "raf.server is no address: $address"
        }
        folder.get().file("BuildFacts.kt").asFile.apply { parentFile.mkdirs() }.writeText(
            """
            |package com.pantrixapp.raf.device
            |
            |internal const val BUILT_FOR_SERVER: String = "$address"
            |internal const val BUILT_VERSION: String = "${version.get()}"
            |internal const val BUILT_NUMBER: String = "${build.get()}"
            |
            """.trimMargin()
        )
    }
}
