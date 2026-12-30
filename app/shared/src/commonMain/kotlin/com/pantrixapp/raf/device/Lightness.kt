package com.pantrixapp.raf.device

import com.pantrixapp.raf.domain.Appearance

/** Whether the app is dark, or null where it is as the device is. */
internal val Appearance.isDark: Boolean?
    get() = when (this) {
        Appearance.System -> null
        Appearance.Light -> false
        Appearance.Dark -> true
    }

/** Tells a platform how light the app is, for what is drawn of it before the app can: its first picture. */
internal fun interface FirstPicture {
    fun tell(appearance: Appearance)
}
