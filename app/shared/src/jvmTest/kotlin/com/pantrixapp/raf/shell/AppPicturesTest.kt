package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The whole app with its bars, over a shop in memory, in every window of the boards. */
class AppPicturesTest {
    @Test
    fun `the first page with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-discover-${window.fileName}", window) { SampleApp(Router()) }
        }
        listOf(BoardWindow.Phone, BoardWindow.Desktop, BoardWindow.Web).forEach { window ->
            keepPicture("app-discover-${window.fileName}-dark", window, dark = true) { SampleApp(Router()) }
        }
        listOf(BoardWindow.Phone, BoardWindow.Desktop).forEach { window ->
            keepPicture("app-discover-${window.fileName}-ar", window, language = AppLanguage.Arabic) {
                SampleApp(Router())
            }
        }
    }

    @Test
    fun `a product with the bar of each window`() {
        BoardWindow.entries.forEach { window ->
            keepPicture("app-product-${window.fileName}", window) { SampleApp(sampleRouter(Route.Product(LAMP))) }
        }
    }

    @Test
    fun `a page that is not written yet`() {
        listOf(BoardWindow.Phone, BoardWindow.Desktop).forEach { window ->
            keepPicture("app-unwritten-${window.fileName}", window) { SampleApp(Router(Place.Cart)) }
        }
    }
}
