package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.ui.Modifier

/** Keeps the system's way back, a drag from the screen's edge, off a control that is dragged there itself. */
internal expect fun Modifier.withoutSystemGestures(): Modifier
