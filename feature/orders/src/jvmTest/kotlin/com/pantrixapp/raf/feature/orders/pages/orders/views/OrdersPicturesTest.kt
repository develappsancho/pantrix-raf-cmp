package com.pantrixapp.raf.feature.orders.pages.orders.views

import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.keepPicture
import com.pantrixapp.raf.domain.AppLanguage
import kotlin.test.Test

/** The page in every state and in every window, as it was when it was last looked at beside its board. */
class OrdersPicturesTest {
    @Test
    fun `every state light and dark`() {
        OrdersSample.entries.forEach { sample ->
            val name = "orders-${sample.name.lowercase()}"
            keepPicture(name) { DrawnOrders(sample) }
            keepPicture("$name-dark", dark = true) { DrawnOrders(sample) }
        }
    }

    @Test
    fun `every window of the boards`() {
        BoardWindow.entries.filter { it != BoardWindow.Phone }.forEach { window ->
            keepPicture("orders-${window.fileName}", window) { DrawnOrders(OrdersSample.Filled) }
        }
    }

    @Test
    fun `the other two languages`() {
        listOf(AppLanguage.Turkish, AppLanguage.Arabic).forEach { language ->
            keepPicture("orders-${language.tag}", language = language) { DrawnOrders(OrdersSample.Filled) }
        }
    }
}
