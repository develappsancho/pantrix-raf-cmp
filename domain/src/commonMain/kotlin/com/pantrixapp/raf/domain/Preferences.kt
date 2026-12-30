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
 */
data class Preferences(val appearance: Appearance = Appearance.System, val allowsMeasuring: Boolean = false)

/** The app's version, as it is told to a person: `1.0.0`. */
data class AppVersion(val name: String)
