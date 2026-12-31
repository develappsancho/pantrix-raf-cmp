package com.pantrixapp.raf.core.navigation

import com.pantrixapp.raf.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AddressesTest {
    private val begin = Route.Root(Place.Discover)
    private val lamp = Route.Product(47)

    @Test
    fun every_page_has_an_address_that_leads_back_to_it() {
        val pages = Place.entries.map(Route::Root) +
            listOf(null, ProductCategory.Kitchen, ProductCategory.Home).map(Route::Catalog) +
            listOf(lamp, Route.Reviews(47), Route.Checkout, Route.Ordered("RF-2612-01")) +
            listOf(Route.Order("RF-2612-01"), Route.SignIn, Route.Cards, Route.Stockroom)
        pages.forEach { page -> assertEquals(page, routeAt(page.address), page.address) }
        assertEquals(pages.size, pages.map { it.address }.toSet().size)
        assertEquals("#product?id=47", lamp.address)
    }

    @Test
    fun an_address_that_names_no_page_leads_nowhere() {
        val nowhere =
            listOf("", "#", "#nowhere", "#%", "#product", "#product?id=lamp", "#ordered", "#ordered?id=", "#order")
        (nowhere + "product?id=47").forEach { address ->
            assertNull(routeAt(address), address)
            assertEquals(listOf(begin), pagesAt(address), "the shop begins where it does")
        }
    }

    @Test
    fun a_page_that_is_opened_by_its_address_has_a_way_back() {
        assertEquals(listOf(begin, lamp), pagesAt("#product?id=47"))
        assertEquals(listOf(begin, lamp, Route.Reviews(47)), pagesAt("#reviews?id=47"))
        assertEquals(listOf(begin, Route.Root(Place.Cart)), pagesAt("#cart"))
        assertEquals(listOf(begin, Route.Root(Place.Cart), Route.Checkout), pagesAt("#checkout"))
        assertEquals(listOf(begin, Route.Root(Place.Orders), Route.Order("RF-1")), pagesAt("#order?id=RF-1"))
        assertEquals(listOf(begin, Route.Root(Place.Account), Route.Cards), pagesAt("#cards"))
        assertEquals(listOf(begin), pagesAt("#discover"))
    }

    @Test
    fun a_trail_is_shown_as_it_was() {
        val router = Router()
        listOf(
            listOf(begin),
            listOf(begin, lamp, Route.Reviews(47)),
            listOf(begin, Route.Root(Place.Search), Route.Catalog(null), lamp),
            listOf(begin, lamp, Route.Root(Place.Cart)),
            listOf(begin, Route.Stockroom),
            listOf(begin, Route.Root(Place.Cart), Route.Checkout, Route.Stockroom)
        ).forEach { trail ->
            router.show(trail)
            assertEquals(trail, router.trail)
            assertEquals(trail.last { it != Route.Stockroom }, router.page)
        }
    }
}
