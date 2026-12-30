package com.pantrixapp.raf.device

import kotlinx.browser.window

internal actual fun deviceLanguageTag(): String = window.navigator.language

internal actual val developmentServer: String = "http://localhost:8190"
