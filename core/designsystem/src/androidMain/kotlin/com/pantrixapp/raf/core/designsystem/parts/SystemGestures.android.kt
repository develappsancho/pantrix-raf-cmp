package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.ui.Modifier

internal actual fun Modifier.withoutSystemGestures(): Modifier = systemGestureExclusion()
