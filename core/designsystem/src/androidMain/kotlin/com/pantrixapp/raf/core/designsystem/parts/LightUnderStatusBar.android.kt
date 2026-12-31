package com.pantrixapp.raf.core.designsystem.parts

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.pantrixui.foundation.theme.PantrixTheme

@Composable
actual fun LightUnderStatusBar(isUnder: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val isLight = PantrixTheme.colors.background.luminance() > HALF
    val window = view.window() ?: return
    val bars = WindowCompat.getInsetsController(window, view)
    // After the theme's own word, which comes first as it changes. Android calls a bar with dark icons a light one.
    SideEffect { bars.isAppearanceLightStatusBars = isUnder || isLight }
    DisposableEffect(bars, isLight) { onDispose { bars.isAppearanceLightStatusBars = isLight } }
}

/** The window a view is in: that of a sheet or a picture over the page, or the app's. */
private fun View.window(): Window? =
    generateSequence(parent) { it.parent }.filterIsInstance<DialogWindowProvider>().firstOrNull()?.window
        ?: context.activity()?.window

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

private const val HALF = 0.5f
