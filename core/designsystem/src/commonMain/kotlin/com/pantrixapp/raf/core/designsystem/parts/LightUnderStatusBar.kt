package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.runtime.Composable

/**
 * Has the status bar's clock and icons be dark over something light that reaches under them, in a dark app too. The
 * theme alone would have them light there.
 *
 * @param isUnder Whether something light is under them now.
 */
@Composable
expect fun LightUnderStatusBar(isUnder: Boolean)
