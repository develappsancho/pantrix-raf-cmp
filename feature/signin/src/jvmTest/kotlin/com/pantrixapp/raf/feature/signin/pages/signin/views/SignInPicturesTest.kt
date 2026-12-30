package com.pantrixapp.raf.feature.signin.pages.signin.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class SignInPicturesTest {
    @Test
    fun `every state light and dark`() {
        SignInSample.entries.forEach { sample ->
            val name = "signin-${sample.name.lowercase()}"
            keepPicture(name) { SignInScreen(sample.state, {}) }
            keepPicture("$name-dark", dark = true) { SignInScreen(sample.state, {}) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("signin-${window.fileName}", window) { SignInScreen(SignInSample.Choosing.state, {}) }
        }
        listOf(BoardWindow.DuoClosed, BoardWindow.DuoOpen, BoardWindow.Desktop).forEach { window ->
            keepPicture("signin-failed-${window.fileName}", window) { SignInScreen(SignInSample.Failed.state, {}) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("signin-${language.tag}", language = language) { SignInScreen(SignInSample.Choosing.state, {}) }
        }
    }
}
