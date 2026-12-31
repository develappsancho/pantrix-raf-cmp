package com.pantrixapp.raf

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.pantrixapp.raf.core.designsystem.theme.rafTypefaces
import com.pantrixapp.raf.device.beginAgain
import com.pantrixapp.raf.device.languageInBrowser
import com.pantrixapp.raf.di.startRaf
import com.pantrixapp.raf.shell.App
import com.pantrixapp.raf.shell.BrowserAddressBar
import com.pantrixapp.raf.shell.Closing
import com.pantrixui.foundation.token.typography.PantrixTypefaceGate
import com.pantrixui.foundation.token.typography.areTypefacesLoaded
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startRaf()
    val addressBar = BrowserAddressBar()
    val typefaces = rafTypefaces(languageInBrowser())
    ComposeViewport(viewportContainerId = "app") {
        // What index.html shows while the app loads stays until its first moment can be drawn whole.
        PantrixTypefaceGate(
            loaded = areTypefacesLoaded(typefaces),
            onShown = { document.getElementById("loading")?.remove() }
        ) {
            App(addressBar, Closing.BeginsAgain(::beginAgain))
        }
    }
}
