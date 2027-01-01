package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreensTest {
    @Test
    fun `each place and each page has a name of its own`() {
        val places = Place.entries.map { Router(it).screenName() }
        assertEquals(listOf("Discover", "Search", "Cart", "Orders", "Account"), places)
        val pages = listOf(
            Route.Catalog(category = null),
            Route.Product(LAMP),
            Route.Reviews(LAMP),
            Route.Checkout,
            Route.Ordered("RF-2612-01"),
            Route.Order("RF-2612-01"),
            Route.SignIn,
            Route.Cards
        )
        assertEquals(
            listOf("Catalog", "Product", "Reviews", "Checkout", "Ordered", "Order", "SignIn", "Cards"),
            pages.map { Router(pages = mapOf(Place.Discover to listOf(it))).screenName() }
        )
    }

    @Test
    fun `the stockroom is named while it stands over a page and the page again after it`() {
        val router = Router()
        router.open(Route.Stockroom)
        assertEquals("Stockroom", router.screenName())
        router.closeStockroom()
        assertEquals("Discover", router.screenName())
    }

    @Test
    fun `whoever pays beside the cart is in the checkout and at every other page in that page`() {
        assertEquals("Checkout", Router(Place.Cart).screenName(paysBesideCart = true))
        assertEquals("Cart", Router(Place.Cart).screenName(paysBesideCart = false))
        assertEquals("Orders", Router(Place.Orders).screenName(paysBesideCart = true))
    }
}
