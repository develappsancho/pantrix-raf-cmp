package com.pantrixapp.raf.device

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.runBlocking
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale

internal actual val developmentServer: String = "http://localhost:8190"

/** `H` is an hour of 24, and `h` one of 12. */
@Composable
internal actual fun countsTo24Hours(): Boolean = remember {
    val locale = Locale.getDefault(Locale.Category.FORMAT)
    'H' in DateTimeFormatterBuilder.getLocalizedDateTimePattern(
        null,
        FormatStyle.SHORT,
        IsoChronology.INSTANCE,
        locale
    )
}

internal actual val isMeasuredHere: Boolean = true

internal actual fun beforeTheFirstWindow(work: suspend () -> Unit) = runBlocking { work() }
