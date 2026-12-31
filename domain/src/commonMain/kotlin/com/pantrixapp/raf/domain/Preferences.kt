package com.pantrixapp.raf.domain

/** How light the app is. */
enum class Appearance {
    /** As the device is. */
    System,
    Light,
    Dark
}

/**
 * What the person has set in the app.
 *
 * @property allowsMeasuring Whether the app may be measured. Nothing is before the person said yes.
 * @property hasAnswered Whether they have said yes or no to that. Who has not is asked as the app is opened.
 */
data class Preferences(
    val appearance: Appearance = Appearance.System,
    val allowsMeasuring: Boolean = false,
    val hasAnswered: Boolean = allowsMeasuring
) {
    /** The same with the person's answer to whether the app may be measured. */
    fun answered(allowsMeasuring: Boolean): Preferences = copy(allowsMeasuring = allowsMeasuring, hasAnswered = true)
}

/** The app's version, as it is told to a person: `1.0.0`. */
data class AppVersion(val name: String)
