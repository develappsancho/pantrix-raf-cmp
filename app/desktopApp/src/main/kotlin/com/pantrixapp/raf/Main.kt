package com.pantrixapp.raf

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.pantrixapp.raf.di.startRaf
import com.pantrixapp.raf.shell.App
import com.pantrixapp.raf.shell.Closing
import java.awt.Dimension

fun main() {
    // Ktor writes its log to SLF4J, which would say in the terminal that nobody reads it here.
    System.setProperty("slf4j.internal.verbosity", "ERROR")
    startRaf()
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

private const val LEAST_WIDTH = 390
private const val LEAST_HEIGHT = 420
