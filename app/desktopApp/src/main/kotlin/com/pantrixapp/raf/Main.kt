package com.pantrixapp.raf

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.di.startRaf
import com.pantrixapp.raf.shell.App
import com.pantrixapp.raf.shell.Closing
import java.awt.Dimension

fun main() {
    // Ktor writes its log to SLF4J, which would say in the terminal that nobody reads it here.
    System.setProperty("slf4j.internal.verbosity", "ERROR")
    startRaf(builtFor())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(size = DpSize(1440.dp, 900.dp)),
            title = "Raf"
        ) {
            // As narrow and as low as the smallest window that is drawn.
            window.minimumSize = Dimension(LEAST_WIDTH, LEAST_HEIGHT)
            App(closing = Closing.Closes(::exitApplication))
        }
    }
}

/** The Pantrix server and the key Gradle gives the app, or null for a build that has none. */
private fun builtFor(): MeasuringTarget? {
    val address = told("raf.pantrix.url") ?: return null
    val key = told("raf.pantrix.key") ?: return null
    return MeasuringTarget(address, key)
}

private fun told(name: String): String? = System.getProperty(name)?.ifBlank { null }

private const val LEAST_WIDTH = 390
private const val LEAST_HEIGHT = 420
