package com.pantrixapp.raf.feature.account.pages.consent.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The question in every state and in every window, as it was when it was last looked at beside its board. */
class ConsentPicturesTest {
    @Test
    fun `every state light and dark`() {
        ConsentSample.entries.forEach { sample ->
            val name = "consent-${sample.name.lowercase()}"
            keepPicture(name) { ConsentScreen(sample.state, {}) }
            keepPicture("$name-dark", dark = true) { ConsentScreen(sample.state, {}) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("consent-${window.fileName}", window) { ConsentScreen(ConsentSample.Asking.state, {}) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("consent-${language.tag}", language = language) {
                ConsentScreen(ConsentSample.Asking.state, {})
            }
        }
    }
}
