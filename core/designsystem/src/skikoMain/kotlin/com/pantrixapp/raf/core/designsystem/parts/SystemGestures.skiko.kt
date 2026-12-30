package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.ui.Modifier

/** Android alone has a way back at both of its edges, as wide as a finger. */
internal actual fun Modifier.withoutSystemGestures(): Modifier = this
