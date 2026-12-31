package com.pantrixapp.raf.device

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** An emulator has the computer it runs on at an address of its own. */
internal actual val developmentServer: String = "http://10.0.2.2:8190"

@Composable
internal actual fun countsTo24Hours(): Boolean = DateFormat.is24HourFormat(LocalContext.current)
