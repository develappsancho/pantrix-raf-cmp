package com.pantrixapp.raf.device

import java.util.Locale

internal actual fun deviceLanguageTag(): String = Locale.getDefault().toLanguageTag()

internal actual val developmentServer: String = "http://localhost:8190"
