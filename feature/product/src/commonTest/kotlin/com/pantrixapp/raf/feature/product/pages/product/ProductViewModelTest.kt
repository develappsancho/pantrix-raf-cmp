package com.pantrixapp.raf.feature.product.pages.product

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.AwaitStock
import com.pantrixapp.raf.domain.AwaitedRepository
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.sampleProduct
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A cart in memory, which waits for [gate] before it is changed. */
private class HeldCart : CartRepository {
    val gate = CompletableDeferred<Unit>()
    var changes = 0
    override val carts = MutableStateFlow(Cart())

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> {
        changes++
        gate.await()
        return change(carts.value).also { carts.value = it.cart }
    }

    override suspend fun takeOut(bought: Cart, owner: Customer?) = error("Nothing is bought here")
}

class ProductViewModelTest {
    private val lamp = ProductId(47)
    private val products = mock<ProductRepository>()
    private val cart = HeldCart().apply { gate.complete(Unit) }
    private val heard = mutableListOf<AppEvent>()
    private val events = object : EventTracking {
        override fun track(event: AppEvent) {
            heard += event
        }
    }

    private val marks = mutableListOf<StageMark>()

    private val awaited = object : AwaitedRepository {
        override val products = MutableStateFlow(emptySet<ProductId>())

        override suspend fun add(id: ProductId) = products.update { it + id }

        override suspend fun remove(id: ProductId) = products.update { it - id }
    }

    private fun viewModel(cart: CartRepository = this.cart) =
        ProductViewModel(
            lamp.number,
            LoadProduct(products),
            AwaitStock(awaited),
            AddToCart(cart),
            WatchCart(cart),
            events,
            marks::add
        )

    private fun loaded(stock: Int = 9, cart: CartRepository = this.cart): ProductViewModel {
        everySuspend { products.product(lamp) } returns Outcome.Success(Fetched(sampleProduct(stock = stock)))
        return viewModel(cart).apply { appear() }
    }

    @Test
    fun `a product is loaded once and counted as seen once`() = runViewModelTest {
        val viewModel = loaded()
        viewModel.appear()
        assertEquals(lamp, viewModel.state.value.product.valueOrNull?.id)
        verifySuspend(exactly(1)) { products.product(lamp) }
        assertEquals(listOf<AppEvent>(AppEvent.ProductViewed(47)), heard)
    }

    @Test
    fun `a product that is gone is told apart from a server that failed`() = runViewModelTest {
        listOf(ShopFailure.NotFound, ShopFailure.Server, ShopFailure.Offline).forEach { failure ->
            everySuspend { products.product(lamp) } returns Outcome.Failed(failure)
            val viewModel = viewModel().apply { appear() }
            assertEquals(LoadState.Failed(failure), viewModel.state.value.product)
        }
        assertTrue(heard.isEmpty())
    }

    @Test
    fun `trying again loads again`() = runViewModelTest {
        everySuspend { products.product(lamp) } returns Outcome.Failed(ShopFailure.Server)
        val viewModel = viewModel().apply { appear() }
        everySuspend { products.product(lamp) } returns Outcome.Success(Fetched(sampleProduct()))
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Retry)
        assertEquals(LoadState.Loading, recording.states[1].product)
        assertNotNull(viewModel.state.value.product.valueOrNull)
    }

    @Test
    fun `the quantity stays between one and what there is`() = runViewModelTest {
        val viewModel = loaded(stock = 2)
        viewModel.onAction(Action.Fewer)
        assertEquals(1, viewModel.state.value.quantity)
        repeat(5) { viewModel.onAction(Action.More) }
        assertEquals(2, viewModel.state.value.quantity)
    }

    @Test
    fun `what is put in the cart is told and counted and the page starts over at one`() = runViewModelTest {
        val viewModel = loaded()
        viewModel.onAction(Action.More)
        viewModel.onAction(Action.AddToCart)
        val state = viewModel.state.value
        assertEquals(2, state.added?.quantity)
        assertEquals(Money(9998), state.added?.cart?.total)
        assertEquals(1, state.quantity)
        assertEquals(2, state.cartCount)
        assertEquals(listOf(AppEvent.ProductViewed(47), AppEvent.AddedToCart(47, quantity = 2)), heard)
        viewModel.onAction(Action.CloseAdded)
        assertNull(viewModel.state.value.added)
    }

    @Test
    fun `the second press of an impatient finger is the same press`() = runViewModelTest {
        val slow = HeldCart()
        val viewModel = loaded(cart = slow)
        repeat(2) { viewModel.onAction(Action.AddToCart) }
        assertTrue(viewModel.state.value.isAdding)
        slow.gate.complete(Unit)
        assertEquals(1, slow.changes)
        assertEquals(1, viewModel.state.value.added?.quantity)
    }

    @Test
    fun `a product that is sold out does not go into the cart`() = runViewModelTest {
        val viewModel = loaded(stock = 0)
        viewModel.onAction(Action.AddToCart)
        assertNull(viewModel.state.value.added)
        viewModel.onAction(Action.AwaitStock)
        assertTrue(viewModel.state.value.isAwaited)
    }

    @Test
    fun `a product is waited for until the server has it again`() = runViewModelTest {
        loaded(stock = 0).onAction(Action.AwaitStock)
        assertTrue(loaded(stock = 0).state.value.isAwaited, "the page was closed in between")
        val older = Fetched(sampleProduct(), Origin.Device(ShopFailure.Offline))
        everySuspend { products.product(lamp) } returns Outcome.Success(older)
        assertTrue(viewModel().apply { appear() }.state.value.isAwaited, "what the device kept is of another day")
        assertFalse(loaded(stock = 3).state.value.isAwaited)
        assertFalse(loaded(stock = 0).state.value.isAwaited, "it was told of")
    }

    @Test
    fun `where the cart holds all there are none is said to go in`() = runViewModelTest {
        cart.carts.value = Cart().adding(sampleProduct(stock = 2), 2).cart
        val viewModel = loaded(stock = 2)
        viewModel.onAction(Action.AddToCart)
        assertEquals(0, viewModel.state.value.added?.quantity)
        assertEquals(listOf<AppEvent>(AppEvent.ProductViewed(47)), heard)
    }

    @Test
    fun `going somewhere closes the sheet first`() = runViewModelTest {
        val viewModel = loaded()
        viewModel.onAction(Action.AddToCart)
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Open(Effect.Cart))
        assertNull(viewModel.state.value.added)
        assertEquals(listOf<Effect>(Effect.Cart), recording.effects)
    }

    @Test
    fun `it is told that the photo was opened as it is shown`() = runViewModelTest {
        val viewModel = loaded()
        assertEquals(emptyList(), marks)
        viewModel.onAction(Action.OpenPhoto)
        assertTrue(viewModel.state.value.showsPhoto)
        viewModel.onAction(Action.ClosePhoto)
        assertEquals(listOf(StageMark.PhotoOpened), marks)
    }
}
