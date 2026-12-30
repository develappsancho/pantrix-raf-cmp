package com.pantrixapp.raf.feature.search.pages.search.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class SearchPicturesTest {
    @Test
    fun `every state light and dark`() {
        SearchSample.entries.forEach { sample ->
            val name = "search-${sample.name.lowercase()}"
            keepPicture(name) { SearchScreen(sample.state, {}) }
            keepPicture("$name-dark", dark = true) { SearchScreen(sample.state, {}) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("search-${window.fileName}", window) { SearchScreen(SearchSample.Idle.state, {}) }
            keepPicture("search-found-${window.fileName}", window) { SearchScreen(SearchSample.Found.state, {}) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("search-${language.tag}", language = language) { SearchScreen(SearchSample.Idle.state, {}) }
            keepPicture("search-found-${language.tag}", language = language) {
                SearchScreen(SearchSample.Found.state, {})
            }
        }
    }
}
