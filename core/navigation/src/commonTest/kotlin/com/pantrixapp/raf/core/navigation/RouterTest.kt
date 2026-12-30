package com.pantrixapp.raf.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import com.pantrixapp.raf.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RouterTest {
    private val router = Router()
    private val lamp = Route.Product(47)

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
        router.close(Place.Discover, Route.Checkout)
        assertEquals(3, router[Place.Discover].size)
        router.close(Place.Discover, lamp)
        assertEquals(Route.Root(Place.Discover), router.page)
    }

    @Test
    fun `a list belongs to the search whichever place it was opened over`() {
        router.open(Route.Catalog(null))
        assertEquals(Place.Discover, router.place)
        assertEquals(Place.Search, router.markedPlace)
    }

    @Test
    fun `the pages that have buttons of their own take the bar's room`() {
        assertTrue(listOf(lamp, Route.Reviews(47), Route.Checkout, Route.SignIn).all { it.hidesBottomBar })
        assertTrue(listOf(Route.Root(Place.Cart), Route.Catalog(null)).none { it.hidesBottomBar })
    }

    @Test
    fun `where the person is outlives the app being made again`() {
        router.open(Route.Catalog(ProductCategory.Kitchen))
        router.open(lamp)
        router.select(Place.Orders)
        val kept = with(Router.Saver) { SaverScope { true }.save(router) }
        val restored = assertNotNull(Router.Saver.restore(assertNotNull(kept)))
        assertEquals(Place.Orders, restored.place)
        assertEquals(router[Place.Discover], restored[Place.Discover])
    }
}
