package com.pantrixapp.raf.domain

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MoneyTest {
    @Test
    fun `a sum of prices is exact`() {
        assertEquals(Money(100), List(10) { Money(10) }.fold(Money.Zero, Money::plus))
        assertEquals(Money(1797), Money(599) * 3)
        assertEquals(49.99, Money(4999).dollars)
    }
}

class ProductTest {
    @Test
    fun `the stock is told by what matters of it`() {
        val told = mapOf(
            -1 to Availability.SoldOut,
            0 to Availability.SoldOut,
            1 to Availability.Few(1),
            10 to Availability.Few(10),
            11 to Availability.Plenty
        )
        told.forEach { (stock, availability) -> assertEquals(availability, sampleProduct(stock = stock).availability) }
    }

    @Test
    fun `a rating is written with one digit a half going up`() {
        val written = mapOf(3.55 to 3.6, 4.5 to 4.5, 3.16 to 3.2, 3.01 to 3.0, 4.25 to 4.3, 5.0 to 5.0)
        written.forEach { (rating, shown) -> assertEquals(shown, sampleProduct(rating = rating).shownRating) }
    }
}

class CartTest {
    private val mug = sampleProduct(49, cents = 599, stock = 75)

    @Test
    fun `the same product twice is one line`() {
        val cart = Cart().adding(sampleProduct(), 1).cart.adding(mug, 2).cart.adding(sampleProduct(), 2).cart
        assertEquals(listOf(47, 49), cart.lines.map { it.id.number })
        assertEquals(5, cart.count)
        assertEquals(Money(3 * 4999 + 2 * 599), cart.total)
        assertEquals(3, cart.quantityOf(ProductId(47)))
        assertEquals(0, cart.quantityOf(ProductId(60)))
    }

    @Test
    fun `there is never more of a product than the shop has`() {
        val two = Cart().adding(sampleProduct(stock = 3), 2)
        assertEquals(2, two.answer)
        val all = two.cart.adding(sampleProduct(stock = 3), 2)
        assertEquals(1, all.answer, "only one more was there to put in")
        assertEquals(3, all.cart.count)
        assertEquals(CartChange(all.cart, 0), all.cart.adding(sampleProduct(60, stock = 0), 1))
    }

    @Test
    fun `none of a product changes nothing`() {
        assertTrue(Cart().adding(mug, 0).cart.isEmpty)
    }
}

class LoadWeeklyShelfTest {
    private val products = mock<ProductRepository>()

    private fun answer(category: ProductCategory, source: Origin = Origin.Server, among: List<Product> = sampleShelf) {
        everySuspend { products.products(category) } returns
            Outcome.Success(Fetched(among.filter { it.category == category }, source))
    }

    @Test
    fun `the picks stand in the week's order out of both categories`() = runTest {
        ProductCategory.entries.forEach { answer(it, among = sampleShelf.reversed() + sampleProduct(58)) }
        val shelf = (LoadWeeklyShelf(products)() as Outcome.Success).value
        assertEquals(LoadWeeklyShelf.Picks, shelf.value.products.map { it.id })
        assertEquals(mapOf(ProductCategory.Home to 4, ProductCategory.Kitchen to 8), shelf.value.counts)
        assertEquals(Origin.Server, shelf.source)
    }

    @Test
    fun `a pick the server did not send is left out`() = runTest {
        ProductCategory.entries.forEach { answer(it, among = sampleShelf.take(3)) }
        val shelf = (LoadWeeklyShelf(products)() as Outcome.Success).value
        assertEquals(listOf(47, 46, 49), shelf.value.products.map { it.id.number })
    }

    @Test
    fun `one half from the device makes the shelf an older one`() = runTest {
        answer(ProductCategory.Home)
        answer(ProductCategory.Kitchen, Origin.Device(ShopFailure.Offline))
        val shelf = (LoadWeeklyShelf(products)() as Outcome.Success).value
        assertEquals(Origin.Device(ShopFailure.Offline), shelf.source)
    }

    @Test
    fun `a failure is told as it is`() = runTest {
        ShopFailure.entries.forEach { failure ->
            answer(ProductCategory.Home)
            everySuspend { products.products(ProductCategory.Kitchen) } returns Outcome.Failed(failure)
            assertEquals(Outcome.Failed(failure), LoadWeeklyShelf(products)())
        }
    }
}
