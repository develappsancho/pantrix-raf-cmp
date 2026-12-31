package com.pantrixapp.raf.device

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

internal actual val developmentServer: String = "http://localhost:8190"

/** `j` stands for the hour as the person has it. `a`, before noon or after it, goes with a clock of twelve hours. */
@Composable
internal actual fun countsTo24Hours(): Boolean = remember {
    NSDateFormatter.dateFormatFromTemplate("j", options = 0u, locale = NSLocale.currentLocale)?.contains('a') != true
}

internal actual val isMeasuredHere: Boolean = true

internal actual fun beforeTheFirstWindow(work: suspend () -> Unit) = runBlocking { work() }
