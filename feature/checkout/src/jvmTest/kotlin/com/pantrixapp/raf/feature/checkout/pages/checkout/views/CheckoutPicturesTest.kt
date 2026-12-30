package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.feature.checkout.pages.ordered.views.OrderedSample
import com.pantrixapp.raf.feature.checkout.pages.ordered.views.OrderedScreen
import kotlin.test.Test

/** The pages in every state and in every window, as they were when they were last looked at beside their boards. */
class CheckoutPicturesTest {
    private val card = CheckoutSample.Card.state

    @Test
    fun `every state light and dark`() {
        CheckoutSample.entries.forEach { sample ->
            val name = "checkout-${sample.name.lowercase()}"
            keepPicture(name) { CheckoutScreen(sample.state, {}) }
            keepPicture("$name-dark", dark = true) { CheckoutScreen(sample.state, {}) }
        }
    }

    @Test
    fun `the question before leaving`() {
        val leaving = CheckoutSample.Leaving.state
        keepPicture("checkout-leaving-tr", language = AppLanguage.Turkish) { CheckoutScreen(leaving, {}) }
        keepPicture("checkout-leaving-desktop", BoardWindow.Desktop) { CheckoutScreen(leaving, {}) }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("checkout-${window.fileName}", window) { InItsPlace(card, window) }
        }
        keepPicture("checkout-desktop-dark", BoardWindow.Desktop, dark = true) { CheckoutScreen(card, {}) }
        listOf(BoardWindow.FoldOpen, BoardWindow.FoldOnATable, BoardWindow.Desktop).forEach { window ->
            keepPicture("checkout-declined-${window.fileName}", window) {
                InItsPlace(CheckoutSample.Declined.state, window)
            }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("checkout-${language.tag}", language = language) { CheckoutScreen(card, {}) }
            listOf(CheckoutSample.CardWrong, CheckoutSample.Declined, CheckoutSample.Address).forEach { sample ->
                val name = "checkout-${sample.name.lowercase()}-${language.tag}"
                keepPicture(name, language = language) { CheckoutScreen(sample.state, {}) }
            }
        }
    }

    @Test
    fun `an order that was placed`() {
        OrderedSample.entries.forEach { sample ->
            val name = "ordered-${sample.name.lowercase()}"
            keepPicture(name) { OrderedScreen(sample.state, {}, {}) }
            keepPicture("$name-dark", dark = true) { OrderedScreen(sample.state, {}, {}) }
        }
        val paid = OrderedSample.Paid.state
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("ordered-${window.fileName}", window) { OrderedScreen(paid, {}, {}) }
        }
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("ordered-${language.tag}", language = language) { OrderedScreen(paid, {}, {}) }
        }
    }
}
