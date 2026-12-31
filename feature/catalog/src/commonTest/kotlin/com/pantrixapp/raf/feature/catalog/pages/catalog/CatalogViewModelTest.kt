package com.pantrixapp.raf.feature.catalog.pages.catalog

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Added
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Effect
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import dev.mokkery.answering.calls
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {
    private val products = mock<ProductRepository>()
    private val orders = mutableListOf<ProductOrder>()
    private val cart = HeldCart()
    private val events = mutableListOf<AppEvent>()

    private fun answer(source: Origin = Origin.Server) = ProductCategory.entries.forEach { category ->
        everySuspend { products.products(category, any()) } calls { (_: ProductCategory, order: ProductOrder) ->
            orders += order
            Outcome.Success(Fetched(sampleCatalog.filter { it.category == category }, source))
        }
    }

    private fun fail(why: ShopFailure) {
        everySuspend { products.products(any(), any()) } calls { (_: ProductCategory, order: ProductOrder) ->
            orders += order
            Outcome.Failed(why)
        }
    }

    private val marks = mutableListOf<StageMark>()

    private val memory = PageMemory.Short()

    private fun opened(category: ProductCategory? = ProductCategory.Kitchen) =
        CatalogViewModel(
            category,
            LoadCatalog(products),
            AddToCart(cart),
            object : EventTracking {
                override fun track(event: AppEvent) {
                    events += event
                }
            },
            marks::add,
            memory
        ).apply { appear() }

    private fun CatalogViewModel.now() = state.value

    private fun CatalogViewModel.first() = now().shown?.first()

    @Test
    fun `a shelf comes in the shop's order`() = runViewModelTest {
        answer()
        assertEquals("Pot", opened().first()?.name)
        assertEquals("Table lamp", opened(category = null).first()?.name)
    }

    @Test
    fun `another order asks the server anew and the same one does not`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.SetOrder(ProductOrder.Cheapest))
        assertTrue(recording.states.any { it.products == LoadState.Loading })
        assertEquals(Money(599), viewModel.first()?.price)
        viewModel.onAction(Action.SetOrder(ProductOrder.Cheapest))
        assertEquals(listOf(ProductOrder.Popular, ProductOrder.Cheapest), orders)
    }

    @Test
    fun `an order chosen in the sheet holds once it is taken`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.OpenOrder)
        assertEquals(Sheet.Order(ProductOrder.Popular), viewModel.now().sheet)
        viewModel.onAction(Action.Draft(Sheet.Order(ProductOrder.Dearest)))
        assertEquals(ProductOrder.Popular, viewModel.now().order)
        viewModel.onAction(Action.TakeDraft)
        assertEquals(ProductOrder.Dearest, viewModel.now().order)
        assertNull(viewModel.now().sheet)
        assertEquals(Money(3999), viewModel.first()?.price)
    }

    @Test
    fun `the sheet says how many would be left and closing it changes nothing`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.OpenFilter)
        assertEquals(15, viewModel.now().draftCount)
        val draft = ProductFilter(most = Money.ofDollars(20), leastRating = 4)
        viewModel.onAction(Action.Draft(Sheet.Filter(draft)))
        assertEquals(8, viewModel.now().draftCount)
        assertEquals(15, viewModel.now().shown?.size)
        viewModel.onAction(Action.CloseSheet)
        assertTrue(viewModel.now().filter.isEmpty)
        // A drag that ends after the sheet has closed does not bring it back.
        viewModel.onAction(Action.Draft(Sheet.Filter(draft)))
        assertNull(viewModel.now().sheet)
    }

    @Test
    fun `a filter asks nobody and stays as the order changes`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.OpenFilter)
        viewModel.onAction(Action.Draft(Sheet.Filter(ProductFilter(leastRating = 4))))
        viewModel.onAction(Action.TakeDraft)
        val left = viewModel.now().shown?.size
        assertEquals(1, orders.size)
        viewModel.onAction(Action.SetOrder(ProductOrder.Name))
        assertEquals(left, viewModel.now().shown?.size)
        viewModel.onAction(Action.SetFilter(ProductFilter()))
        assertEquals(15, viewModel.now().shown?.size)
    }

    @Test
    fun `a shelf that failed keeps the order and comes in it by trying again`() = runViewModelTest {
        answer()
        val viewModel = opened()
        fail(ShopFailure.Server)
        viewModel.onAction(Action.SetOrder(ProductOrder.Cheapest))
        assertEquals(LoadState.Failed(ShopFailure.Server), viewModel.now().products)
        answer()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Refresh)
        assertTrue(recording.states.any { it.products == LoadState.Loading }, "a press is seen where it was made")
        assertEquals(Money(599), viewModel.first()?.price)
    }

    @Test
    fun `a pull asks again with the products still there`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Refresh)
        assertTrue(recording.states.any { it.isRefreshing })
        assertTrue(recording.states.none { it.products == LoadState.Loading })
        assertFalse(viewModel.now().isRefreshing)
    }

    @Test
    fun `an older shelf is asked for again without a word and in its order`() = runViewModelTest {
        answer(Origin.Device(ShopFailure.Offline))
        val viewModel = opened()
        viewModel.onAction(Action.SetOrder(ProductOrder.Cheapest))
        assertEquals(1, viewModel.now().missed)
        val recording = viewModel.record(this)
        viewModel.onAction(Action.AskAgain)
        assertEquals(2, viewModel.now().missed)
        answer()
        viewModel.onAction(Action.AskAgain)
        assertEquals(0 to null, viewModel.now().run { missed to older })
        assertEquals(ProductOrder.Cheapest, orders.last())
        assertTrue(recording.states.none { it.isRefreshing || it.products == LoadState.Loading })
    }

    @Test
    fun `coming back asks again for an older shelf alone`() = runViewModelTest {
        answer(Origin.Device(ShopFailure.Offline))
        val viewModel = opened()
        assertEquals(ShopFailure.Offline, viewModel.now().older)
        answer()
        viewModel.appear()
        assertNull(viewModel.now().older)
        viewModel.appear()
        assertEquals(2, orders.size)
    }

    @Test
    fun `each way out is asked for once`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val recording = viewModel.record(this)
        val ways = listOf(Effect.Back, Effect.Product(sampleCatalog.first().id), Effect.Search, Effect.Stockroom)
        ways.forEach { viewModel.onAction(Action.Open(it)) }
        assertEquals(ways, recording.effects)
    }

    @Test
    fun `a product a mouse is on goes into the cart and says so for a moment`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val mug = sampleCatalog.first { it.id.number == 49 }
        viewModel.onAction(Action.Add(mug))
        assertEquals(Added(mug.id, quantity = 1), viewModel.now().added)
        // While it says so another press is none.
        viewModel.onAction(Action.Add(mug))
        assertEquals(1, cart.held.quantityOf(mug.id))
        advanceTimeBy(3.seconds)
        assertNull(viewModel.now().added)
        viewModel.onAction(Action.Add(mug))
        assertEquals(2, cart.held.quantityOf(mug.id))
        assertEquals(List(2) { AppEvent.AddedToCart(49, 1) }, events.toList())
    }

    @Test
    fun `where the cart has all there are none goes in and that is said`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val last = sampleCatalog.first().copy(stock = 1)
        cart.held = Cart().adding(last, 1).cart
        viewModel.onAction(Action.Add(last))
        assertEquals(Added(last.id, quantity = 0), viewModel.now().added)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `it is told that the list is put in another order and of nothing else`() = runViewModelTest {
        answer()
        val viewModel = opened()
        assertEquals(emptyList(), marks)
        viewModel.onAction(Action.SetOrder(ProductOrder.Popular))
        viewModel.onAction(Action.SetOrder(ProductOrder.Cheapest))
        assertEquals(listOf(StageMark.ListReordered), marks)
    }

    @Test
    fun `the order and the filter are there again as the app is made anew`() = runViewModelTest {
        answer()
        val filter = ProductFilter(most = Money(3000), leastRating = 4, isInStockOnly = true)
        opened().run {
            onAction(Action.SetOrder(ProductOrder.Dearest))
            onAction(Action.SetFilter(filter))
        }
        orders.clear()
        marks.clear()
        val again = opened()
        assertEquals(ProductOrder.Dearest to filter, again.now().order to again.now().filter)
        assertEquals(listOf(ProductOrder.Dearest), orders, "the server is asked for that order at once")
        assertEquals(emptyList(), marks, "nobody has put it in another order")
        again.onAction(Action.SetFilter(ProductFilter()))
        assertEquals(ProductFilter(), opened().now().filter)
        memory.forget()
        assertEquals(ProductOrder.Popular, opened().now().order, "another page")
    }
}

private class HeldCart(var held: Cart = Cart()) : CartRepository {
    override val carts: Flow<Cart> get() = flowOf(held)

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        change(held).also { held = it.cart }

    override suspend fun takeOut(bought: Cart, owner: Customer?) {
        held = held.without(bought)
    }
}
