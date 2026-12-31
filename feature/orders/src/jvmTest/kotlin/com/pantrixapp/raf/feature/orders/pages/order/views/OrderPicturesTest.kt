package com.pantrixapp.raf.feature.orders.pages.order.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class OrderPicturesTest {
    @Test
    fun `every state light and dark`() {
        OrderSample.entries.forEach { sample ->
            val name = "order-${sample.name.lowercase()}"
            keepPicture(name) { DrawnOrder(sample) }
            keepPicture("$name-dark", dark = true) { DrawnOrder(sample) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("order-${window.fileName}", window) { DrawnOrder(OrderSample.OnItsWay) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("order-${language.tag}", language = language) { DrawnOrder(OrderSample.OnItsWay) }
        }
    }
}
