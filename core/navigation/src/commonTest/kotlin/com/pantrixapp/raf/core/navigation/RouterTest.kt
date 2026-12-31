package com.pantrixapp.raf.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import com.pantrixapp.raf.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RouterTest {
    private val router = Router()
    private val lamp = Route.Product(47)
    private val kitchen = Route.Catalog(ProductCategory.Kitchen)

    @Test
    fun `each place keeps its pages while another is looked at`() {
        router.open(lamp)
        router.select(Place.Cart)
        assertEquals(Route.Root(Place.Cart), router.page)
        router.select(Place.Discover)
        assertEquals(listOf(Route.Root(Place.Discover), lamp), router[Place.Discover])
    }

    @Test
    fun `a place chosen while it is open goes back to its first page`() {
        router.open(lamp)
        router.select(Place.Discover)
        assertEquals(Route.Root(Place.Discover), router.page)
    }

    @Test
    fun `the way back closes a page and then leads to where the shop begins`() {
        router.select(Place.Search)
        router.open(lamp)
        router.back()
        assertEquals(Route.Root(Place.Search), router.page)
        router.back()
        assertEquals(Place.Discover, router.place)
    }

    @Test
    fun `the same page is not opened twice by two presses`() {
        router.open(lamp)
        router.open(lamp)
        assertEquals(2, router[Place.Discover].size)
    }

    @Test
    fun `leaving a place closes its pages`() {
        router.open(lamp)
        router.open(Route.Reviews(47))
        router.leave(Place.Cart)
        assertEquals(Place.Cart, router.place)
        assertEquals(1, router[Place.Discover].size)
    }

    @Test
    fun `an order leads back to the shelf and not to the product that was looked at last`() {
        router.open(lamp)
        router.select(Place.Cart)
        router.show(Place.Cart, Route.Ordered("RF-2612-01"))
        router.leave(Place.Discover)
        assertEquals(Route.Root(Place.Discover), router.page)
        assertEquals(1, router[Place.Cart].size)
    }

    @Test
    fun `an order takes the room of the checkout it came from also while another place is looked at`() {
        router.select(Place.Cart)
        router.open(Route.Checkout)
        router.select(Place.Discover)
        router.show(Place.Cart, Route.Ordered("RF-2612-01"))
        assertEquals(Place.Discover, router.place)
        assertEquals(listOf(Route.Root(Place.Cart), Route.Ordered("RF-2612-01")), router[Place.Cart])
    }

    @Test
    fun `a page is closed with what is over it and nothing where it is not open`() {
        router.open(lamp)
        router.open(Route.Reviews(47))
        router.close { it == Route.Checkout }
        assertEquals(3, router[Place.Discover].size)
        router.close { it == lamp }
        assertEquals(Route.Root(Place.Discover), router.page)
    }

    @Test
    fun `a list belongs to the search whichever place it was opened over`() {
        router.open(Route.Catalog(null))
        assertEquals(Place.Discover, router.place)
        assertEquals(Place.Search, router.markedPlace)
    }

    @Test
    fun `going to type begins the search anew and going there does not`() {
        router.select(Place.Search)
        router.open(kitchen)
        router.select(Place.Discover)
        router.select(Place.Search)
        assertEquals(kitchen, router.page)
        assertFalse(router.isAskedToType)
        router.search()
        assertEquals(Route.Root(Place.Search), router.page)
        assertTrue(router.isAskedToType)
    }

    @Test
    fun `a product stands beside its list or on a page of its own as the window has room`() {
        router.open(kitchen)
        router.lookAt(Route.Product(71), isBeside = false)
        assertEquals(Route.Product(71), router.page)
        router.moveLooked(isBeside = true) { it is Route.Catalog }
        assertEquals(kitchen, router.page)
        assertEquals<Route?>(Route.Product(71), router.lookedAt[kitchen])
        router.lookAt(Route.Product(54), isBeside = true)
        assertEquals(kitchen, router.page)
        router.moveLooked(isBeside = false) { it is Route.Catalog }
        assertEquals(listOf(Route.Root(Place.Discover), kitchen, Route.Product(54)), router[Place.Discover])
    }

    @Test
    fun `a list nothing was looked at in stays as the window changes and so does a product with no list`() {
        router.open(kitchen)
        router.select(Place.Cart)
        router.open(lamp)
        listOf(true, false).forEach { isBeside -> router.moveLooked(isBeside) { it is Route.Catalog } }
        assertEquals(lamp, router.page)
        assertEquals(kitchen, router[Place.Discover].last())
    }

    @Test
    fun `an order stands beside the others in the same way and what else is open over them does not`() {
        val orders = Route.Root(Place.Orders)
        val order = Route.Order("RF-2612-01")
        router.select(Place.Orders)
        router.lookAt(order, isBeside = false)
        router.moveLooked(isBeside = true) { it == orders }
        assertEquals(orders, router.page)
        // The shelves have no room of their own for it, and are not moved.
        router.moveLooked(isBeside = false) { it is Route.Catalog }
        assertEquals(orders, router.page)
        router.moveLooked(isBeside = false) { it == orders }
        assertEquals(order, router.page)
        router.back()
        router.open(Route.Cards)
        router.moveLooked(isBeside = true) { it == orders }
        assertEquals(Route.Cards, router.page)
    }

    @Test
    fun `the stockroom stands over the page that is open and the way back closes it first`() {
        router.open(lamp)
        router.open(Route.Stockroom)
        assertEquals(lamp, router.page)
        assertEquals(listOf(Route.Root(Place.Discover), lamp, Route.Stockroom), router.trail)
        router.back()
        assertFalse(router.showsStockroom)
        assertEquals(lamp, router.page)
        router.back()
        assertEquals(Route.Root(Place.Discover), router.page)
    }

    @Test
    fun `a second press on an order is not taken for a list of its own`() {
        val order = Route.Order("RF-2612-01")
        router.select(Place.Orders)
        repeat(2) { router.lookAt(order, isBeside = false) }
        assertEquals(mapOf<Route, Route>(Route.Root(Place.Orders) to order), router.lookedAt.toMap())
        assertEquals(2, router[Place.Orders].size)
    }

    @Test
    fun `what was a customer's is closed and forgotten`() {
        router.select(Place.Orders)
        router.lookAt(Route.Order("RF-2612-01"), isBeside = false)
        router.show(Place.Cart, Route.Checkout)
        router.select(Place.Discover)
        router.open(kitchen)
        router.lookAt(lamp, isBeside = true)
        router.close { it.isCustomers }
        assertEquals(listOf(1, 1, 2), listOf(Place.Orders, Place.Cart, Place.Discover).map { router[it].size })
        assertEquals(mapOf<Route, Route>(kitchen to lamp), router.lookedAt.toMap())
    }

    @Test
    fun `the pages that have buttons of their own take the bar's room`() {
        assertTrue(listOf(lamp, Route.Reviews(47), Route.Checkout, Route.SignIn).all { it.hidesBottomBar })
        assertTrue(listOf(Route.Root(Place.Cart), Route.Catalog(null)).none { it.hidesBottomBar })
    }

    @Test
    fun `where the person is outlives the app being made again`() {
        router.search()
        router.select(Place.Discover)
        router.open(kitchen)
        router.lookAt(lamp, isBeside = false)
        router.select(Place.Orders)
        router.visitShop()
        router.open(Route.Stockroom)
        val kept = with(Router.Saver) { SaverScope { true }.save(router) }
        val restored = assertNotNull(Router.Saver.restore(assertNotNull(kept)))
        assertEquals(Place.Orders, restored.place)
        assertEquals(router[Place.Discover], restored[Place.Discover])
        assertEquals<Route?>(lamp, restored.lookedAt[kitchen])
        assertTrue(restored.showsStockroom)
        assertEquals(1, restored.visit)
        // Made again, in another language too, it is no call to type.
        assertFalse(restored.isAskedToType)
    }
}
