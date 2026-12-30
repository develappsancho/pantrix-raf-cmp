plugins {
    // Loaded once here, and not again by each module. It brings every other plugin with it, so a module
    // applies those by their names alone.
    alias(libs.plugins.raf.kmp.library) apply false
    alias(libs.plugins.kover)
}

// build-plugins and the backend are builds of their own, which a task run by its name here does not reach.
listOf("lintKotlin", "formatKotlin", "detekt").forEach { name ->
    tasks.register(name) {
        group = "verification"
        description = "Runs $name in build-plugins and in the backend."
        if (name != "detekt") dependsOn(gradle.includedBuild("build-plugins").task(":convention:$name"))
        dependsOn(gradle.includedBuild("backend").task(":app:$name"))
    }
}

// What the tests reach, of all the modules at once: ./gradlew koverHtmlReport
dependencies {
    subprojects.filter { it.buildFile.exists() && it.path != ":core:testing" }.forEach { kover(it) }
}
