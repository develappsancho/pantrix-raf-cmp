package com.pantrixapp.raf.feature.discover.pages.discover.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class DiscoverPicturesTest {
    @Test
    fun `every state, light and dark`() {
        DiscoverSample.entries.forEach { sample ->
            val name = "discover-${sample.name.lowercase()}"
            keepPicture(name) { DiscoverScreen(sample.state) {} }
            keepPicture("$name-dark", dark = true) { DiscoverScreen(sample.state) {} }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("discover-${window.fileName}", window) { DiscoverScreen(DiscoverSample.Filled.state) {} }
        }
    }

    @Test
    fun `the desktop and the web in the dark`() {
        listOf(BoardWindow.Desktop, BoardWindow.Web).forEach { window ->
            keepPicture("discover-${window.fileName}-dark", window, dark = true) {
                DiscoverScreen(DiscoverSample.Filled.state) {}
            }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            listOf(BoardWindow.Phone, BoardWindow.Desktop).forEach { window ->
                keepPicture("discover-${window.fileName}-${language.tag}", window, language = language) {
                    DiscoverScreen(DiscoverSample.Filled.state) {}
                }
            }
        }
        keepPicture("discover-fold-book-ar", BoardWindow.FoldAsABook, language = AppLanguage.Arabic) {
            DiscoverScreen(DiscoverSample.Filled.state) {}
        }
    }
}
