package com.pantrixapp.raf.device

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

internal actual fun deviceLanguageTag(): String = NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"

internal actual val developmentServer: String = "http://localhost:8190"
