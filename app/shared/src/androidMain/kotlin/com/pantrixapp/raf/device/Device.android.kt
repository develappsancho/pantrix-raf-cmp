package com.pantrixapp.raf.device

import java.util.Locale

internal actual fun deviceLanguageTag(): String = Locale.getDefault().toLanguageTag()

/** An emulator has the computer it runs on at an address of its own. */
internal actual val developmentServer: String = "http://10.0.2.2:8190"
