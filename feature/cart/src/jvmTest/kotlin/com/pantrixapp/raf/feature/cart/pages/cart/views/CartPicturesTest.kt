package com.pantrixapp.raf.feature.cart.pages.cart.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class CartPicturesTest {
    private val filled = CartSample.Filled.state

    @Test
    fun `every state light and dark`() {
        CartSample.entries.forEach { sample ->
            val name = "cart-${sample.name.lowercase()}"
            keepPicture(name) { CartScreen(sample.state, {}) {} }
            keepPicture("$name-dark", dark = true) { CartScreen(sample.state, {}) {} }
        }
    }

    @Test
    fun `what was taken out in wider windows`() {
        listOf(BoardWindow.FoldOpen, BoardWindow.Desktop).forEach { window ->
            keepPicture("cart-takenout-${window.fileName}", window) { CartScreen(CartSample.TakenOut.state, {}) {} }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("cart-${window.fileName}", window) { CartScreen(filled, {}) { CheckoutPlace() } }
        }
        keepPicture("cart-desktop-dark", BoardWindow.Desktop, dark = true) { CartScreen(filled, {}) {} }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("cart-${language.tag}", language = language) { CartScreen(filled, {}) {} }
        }
        keepPicture("cart-phone-side-ar", BoardWindow.PhoneOnItsSide, language = AppLanguage.Arabic) {
            CartScreen(filled, {}) {}
        }
    }
}
