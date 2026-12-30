package com.pantrixapp.raf.feature.account.pages.account.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class AccountPicturesTest {
    @Test
    fun `every state light and dark`() {
        AccountSample.entries.forEach { sample ->
            val name = "account-${sample.name.lowercase()}"
            keepPicture(name) { DrawnAccount(sample) }
            keepPicture("$name-dark", dark = true) { DrawnAccount(sample) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("account-${window.fileName}", window) { DrawnAccount(AccountSample.SignedIn) }
            keepPicture("account-cards-${window.fileName}", window) { DrawnAccount(AccountSample.Cards) }
        }
        listOf(BoardWindow.DuoClosed, BoardWindow.DuoOpen, BoardWindow.Desktop).forEach { window ->
            keepPicture("account-languages-${window.fileName}", window) { DrawnAccount(AccountSample.Languages) }
            keepPicture("account-signingout-${window.fileName}", window) { DrawnAccount(AccountSample.SigningOut) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            listOf(AccountSample.SignedIn, AccountSample.Languages, AccountSample.Measured).forEach { sample ->
                keepPicture("account-${sample.name.lowercase()}-${language.tag}", language = language) {
                    DrawnAccount(sample)
                }
            }
        }
    }
}
