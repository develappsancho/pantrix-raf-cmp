package com.pantrixapp.raf.feature.cart.pages.cart

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.ChangeCart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.domain.sampleWork
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Shortage
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CartViewModelTest {
    private val lamp = ProductId(47)
    private val mug = ProductId(49)
    private val board = ProductId(53)
    private val cart = HeldCart(sampleCart)
    private val products = mock<ProductRepository>()
    private val customer = MutableStateFlow<Customer?>(sampleCustomer)
    private val addresses = mock<AddressRepository> {
        every { books } returns flowOf(AddressBook(listOf(sampleHome, sampleWork), sampleHome))
    }

    private fun answer(shop: List<Product> = sampleBought) = ProductCategory.entries.forEach { category ->
        everySuspend { products.products(category) } returns
            Outcome.Success(Fetched(shop.filter { it.category == category }))
    }

    private fun opened() = CartViewModel(
        WatchCart(cart),
        CheckCart(cart, products),
        ChangeCart(cart),
        Addresses(addresses),
        WatchCustomer(mock<SessionRepository> { every { customers } returns customer })
    ).apply { appear() }

    @Test
    fun `a guest is asked who the order is for and a customer goes on to the checkout`() = runViewModelTest {
        answer()
        customer.value = null
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Checkout)
        assertTrue(viewModel.state.value.asksForCustomer)
        viewModel.onAction(Action.CloseCustomerQuestion)
        assertFalse(viewModel.state.value.asksForCustomer)
        viewModel.onAction(Action.Checkout)
        viewModel.onAction(Action.Open(Effect.SignIn))
        assertFalse(viewModel.state.value.asksForCustomer, "coming back is no reason to ask again")
        customer.value = sampleCustomer
        viewModel.onAction(Action.Checkout)
        assertEquals(listOf<Effect>(Effect.SignIn, Effect.Checkout), recording.effects)
    }

    @Test
    fun `the lines have their products and the sum its shipping`() = runViewModelTest {
        answer()
        val state = opened().state.value
        assertEquals(listOf("Table lamp", "Black mug", "Chopping board"), state.rows.map { it.product.name })
        assertEquals(Money(7496), state.bill.total)
        assertEquals(sampleHome, state.address)
        assertTrue(state.shortages.isEmpty())
    }

    @Test
    fun `a quantity is changed in the cart itself`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.SetQuantity(mug, 3))
        assertEquals(3, viewModel.state.value.cart?.quantityOf(mug))
        assertEquals(3, cart.held.value.quantityOf(mug))
    }

    @Test
    fun `what is taken out can be put back where it was`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.Remove(mug))
        assertEquals("Black mug", viewModel.state.value.removed?.name)
        assertEquals(listOf(lamp, board), viewModel.state.value.rows.map { it.line.id })
        viewModel.onAction(Action.PutBack)
        assertNull(viewModel.state.value.removed)
        assertEquals(sampleCart, viewModel.state.value.cart)
        viewModel.onAction(Action.Remove(lamp))
        viewModel.onAction(Action.ForgetRemoved)
        viewModel.onAction(Action.PutBack)
        assertEquals(listOf(mug, board), viewModel.state.value.rows.map { it.line.id })
    }

    @Test
    fun `a shortage is told until the person changes that line`() = runViewModelTest {
        answer(sampleBought.map { if (it.id == mug) it.copy(stock = 3) else it })
        cart.held.value = sampleCart.withQuantity(mug, 5)
        val viewModel = opened()
        assertEquals(listOf(Shortage(mug, "Black mug", wanted = 5, left = 3)), viewModel.state.value.shortages)
        viewModel.onAction(Action.SetQuantity(lamp, 2))
        assertEquals(1, viewModel.state.value.shortages.size)
        viewModel.onAction(Action.SetQuantity(mug, 2))
        assertTrue(viewModel.state.value.shortages.isEmpty())
    }

    @Test
    fun `what is sold out goes out of the cart and is told until the person does something`() = runViewModelTest {
        answer(sampleBought.map { if (it.id == mug) it.copy(stock = 0) else it })
        val viewModel = opened()
        assertEquals(listOf(Shortage(mug, "Black mug", wanted = 2, left = 0)), viewModel.state.value.shortages)
        assertEquals(listOf(lamp, board), viewModel.state.value.rows.map { it.line.id })
        viewModel.onAction(Action.SetQuantity(lamp, 2))
        assertTrue(viewModel.state.value.shortages.isEmpty())
    }

    @Test
    fun `the stock is looked at again as the person comes back with the products still there`() = runViewModelTest {
        answer()
        val viewModel = opened()
        answer(sampleBought.map { if (it.id == mug) it.copy(stock = 1) else it })
        val recording = viewModel.record(this)
        viewModel.appear()
        assertEquals(1, viewModel.state.value.shortages.single().left)
        assertTrue(recording.states.none { it.products == LoadState.Loading })
    }

    @Test
    fun `a cart whose products cannot be had says so and is tried again`() = runViewModelTest {
        everySuspend { products.products(any()) } returns Outcome.Failed(ShopFailure.Server)
        val viewModel = opened()
        assertEquals(LoadState.Failed(ShopFailure.Server), viewModel.state.value.products)
        answer()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Retry)
        assertTrue(recording.states.any { it.products == LoadState.Loading })
        assertEquals(3, viewModel.state.value.rows.size)
    }

    @Test
    fun `each way out is asked for once`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val recording = viewModel.record(this)
        val ways = listOf(Effect.Checkout, Effect.Shop, Effect.Stockroom)
        ways.forEach { viewModel.onAction(Action.Open(it)) }
        assertEquals(ways, recording.effects)
    }
}

/** A cart in memory. */
private class HeldCart(cart: Cart) : CartRepository {
    val held = MutableStateFlow(cart)
    override val carts = held

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        change(held.value).also { held.value = it.cart }

    override suspend fun takeOut(bought: Cart, owner: Customer?) {
        held.value = held.value.without(bought)
    }
}
