package com.pantrixapp.raf.device

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.runBlocking

/** An emulator has the computer it runs on at an address of its own. */
internal actual val developmentServer: String = "http://10.0.2.2:8190"

@Composable
internal actual fun countsTo24Hours(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

internal actual val isMeasuredHere: Boolean = true

internal actual fun beforeTheFirstWindow(work: suspend () -> Unit) = runBlocking { work() }
