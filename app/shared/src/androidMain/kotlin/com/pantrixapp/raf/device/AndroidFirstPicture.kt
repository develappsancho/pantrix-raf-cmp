package com.pantrixapp.raf.device

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import com.pantrixapp.raf.domain.Appearance

/** Android draws the app's first picture itself, and from Android 12 on as light as the app says. */
internal class AndroidFirstPicture(private val context: Context) : FirstPicture {
    override fun tell(appearance: Appearance) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (appearance) {
                Appearance.System -> UiModeManager.MODE_NIGHT_AUTO
                Appearance.Light -> UiModeManager.MODE_NIGHT_NO
                Appearance.Dark -> UiModeManager.MODE_NIGHT_YES
            }
        )
    }
}
