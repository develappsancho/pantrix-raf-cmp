package com.pantrixapp.raf.device

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

internal actual val developmentServer: String = "http://localhost:8190"

@Composable
internal actual fun countsTo24Hours(): Boolean = remember { !countsTo12Hours() }

// With `new` before it Kotlin/JS would make one of what `resolvedOptions` gives. It is not needed.
@OptIn(ExperimentalWasmJsInterop::class)
private fun countsTo12Hours(): Boolean =
    js("Intl.DateTimeFormat(undefined, { hour: 'numeric' }).resolvedOptions().hour12 === true")

internal actual val isMeasuredHere: Boolean = false

internal actual fun beforeTheFirstWindow(work: suspend () -> Unit) = Unit
