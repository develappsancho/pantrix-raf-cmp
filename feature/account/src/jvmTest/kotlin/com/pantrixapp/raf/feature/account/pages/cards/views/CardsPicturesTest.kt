package com.pantrixapp.raf.feature.account.pages.cards.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class CardsPicturesTest {
    @Test
    fun `every state light and dark`() {
        CardsSample.entries.forEach { sample ->
            val name = "cards-${sample.name.lowercase()}"
            keepPicture(name) { CardsScreen(sample.state, {}) }
            keepPicture("$name-dark", dark = true) { CardsScreen(sample.state, {}) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("cards-${window.fileName}", window) { CardsScreen(CardsSample.Known.state, {}) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("cards-${language.tag}", language = language) { CardsScreen(CardsSample.Known.state, {}) }
        }
    }
}
