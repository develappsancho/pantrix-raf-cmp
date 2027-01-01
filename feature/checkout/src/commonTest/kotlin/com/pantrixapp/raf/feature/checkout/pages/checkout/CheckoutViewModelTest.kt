package com.pantrixapp.raf.feature.checkout.pages.checkout

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.CardDeclinedException
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.HandledFailure
import com.pantrixapp.raf.core.analytics.PaymentUnansweredException
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.CardDraft.Fault
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadSavedCards
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.PlaceOrder
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.domain.sampleWork
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Effect
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Step
import dev.mokkery.answering.calls
import dev.mokkery.answering.repeat
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class CheckoutViewModelTest {
    private val events = mutableListOf<AppEvent>()
    private val failures = mutableListOf<HandledFailure>()
    private val cart = HeldCart(sampleCart)
    private val book = MutableStateFlow(AddressBook(listOf(sampleHome, sampleWork), sampleHome))
    private val addresses = mock<AddressRepository> {
        every { books } returns book
        everySuspend { choose(any()) } calls { (id: String) ->
            book.value = book.value.run { copy(chosen = addresses.first { it.id == id }) }
        }
        everySuspend { add(any()) } calls { (draft: AddressDraft) ->
            val added = draft.toAddress("new")
            book.value = AddressBook(book.value.addresses + added, added)
        }
    }
    private val session = mock<SessionRepository> { every { customers } returns flowOf(sampleCustomer) }
    private val payments = mock<PaymentRepository> {
        everySuspend { savedCards() } returns listOf(sampleCard)
        everySuspend { pay(any(), any()) } returns Outcome.Success(Unit)
    }
    private val orders = mock<OrderRepository> {
        everySuspend { place(any(), any(), any(), any()) } calls { call ->
            val (_: Cart, address: Address, payment: Order.Payment) = call
            sampleOrder.copy(address = address, payment = payment)
        }
    }
    private val products = mock<ProductRepository> {
        ProductCategory.entries.forEach { category ->
            everySuspend { products(category) } returns
                Outcome.Success(Fetched(sampleBought.filter { it.category == category }))
        }
    }
    private val clock = object : Clock {
        override fun now() = Instant.parse("2026-12-26T12:00:00Z")
    }

    private fun opened() = CheckoutViewModel(
        WatchCart(cart),
        CheckCart(cart, products),
        Addresses(addresses),
        LoadSavedCards(payments),
        PlaceOrder(session, cart, payments, orders),
        object : EventTracking {
            override fun track(event: AppEvent) {
                events += event
            }
        },
        object : FailureTracking {
            override fun track(failure: HandledFailure) {
                failures += failure
            }
        },
        clock
    ).apply { appear() }

    private fun atTheCard() = opened().apply { onAction(Action.ToCard) }

    private fun CheckoutViewModel.now() = state.value

    private fun paymentsFail(vararg with: PaymentFailure) {
        everySuspend { payments.pay(any(), any()) } sequentially {
            with.forEach { returns(Outcome.Failed(it)) }
            repeat { returns(Outcome.Success(Unit)) }
        }
    }

    @Test
    fun `from the address to the order`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Begin)
        assertEquals(sampleBought, viewModel.now().products)
        viewModel.onAction(Action.ChooseAddress("work"))
        assertEquals(sampleWork, viewModel.now().book.chosen)
        viewModel.onAction(Action.ToCard)
        assertEquals(Step.Card, viewModel.now().step)
        viewModel.onAction(Action.Pay)
        assertEquals(listOf<Effect>(Effect.Ordered(sampleOrder.id)), recording.effects)
        verifySuspend { payments.pay(Money(7496), PaymentMethod.Card(TestCard.Ready)) }
        verifySuspend { orders.place(sampleCart, sampleWork, Order.Payment.Card("0002"), sampleCustomer) }
        val told = listOf(
            AppEvent.CheckoutStarted(products = 4, cents = 7496),
            AppEvent.PaymentSubmitted(cents = 7496),
            AppEvent.OrderCompleted(products = 4, cents = 7496)
        )
        assertEquals(told, events)
        assertEquals(Step.Address, viewModel.now().step, "the next checkout begins where this one did")
        assertTrue(cart.held.value.isEmpty)
    }

    @Test
    fun `coming to pay is counted once and not before the cart is read`() = runViewModelTest {
        cart.held.value = Cart()
        val viewModel = opened()
        viewModel.onAction(Action.Begin)
        assertTrue(events.isEmpty())
        cart.held.value = sampleCart
        viewModel.onAction(Action.Begin)
        viewModel.onAction(Action.ToCard)
        assertEquals(listOf<AppEvent>(AppEvent.CheckoutStarted(products = 4, cents = 7496)), events)
    }

    @Test
    fun `with nothing to pay for the page leads back to the cart`() = runViewModelTest {
        cart.held.value = Cart()
        val viewModel = opened()
        val recording = viewModel.record(this)
        // A browser opens the page by its address, or goes back to it after the order.
        viewModel.onAction(Action.Begin)
        assertEquals(listOf<Effect>(Effect.Cart), recording.effects)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `beside the cart it is counted as the person goes on to the card`() = runViewModelTest {
        val viewModel = opened()
        assertTrue(events.isEmpty())
        viewModel.onAction(Action.ToCard)
        assertEquals(1, events.size)
    }

    @Test
    fun `while the bank is asked a second press pays nothing more and there is no way back`() = runViewModelTest {
        val bank = CompletableDeferred<Unit>()
        everySuspend { payments.pay(any(), any()) } calls {
            bank.await()
            Outcome.Success(Unit)
        }
        val viewModel = atTheCard()
        val recording = viewModel.record(this)
        listOf(Action.Pay, Action.Pay, Action.PayOnDelivery, Action.Back).forEach(viewModel::onAction)
        assertEquals(Step.Paying, viewModel.now().step)
        bank.complete(Unit)
        verifySuspend(exactly(1)) { payments.pay(any(), any()) }
        verifySuspend(exactly(1)) { orders.place(any(), any(), any(), any()) }
        assertEquals(1, recording.effects.size)
    }

    @Test
    fun `a card that is turned down leaves the other ways to pay`() = runViewModelTest {
        paymentsFail(PaymentFailure.Declined)
        val viewModel = atTheCard()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Pay)
        assertEquals(Step.Declined, viewModel.now().step)
        assertEquals(TestCard.Ready, viewModel.now().turnedDown)
        assertIs<CardDeclinedException>(failures.single())
        assertEquals(sampleCard, viewModel.now().offeredCard)
        assertEquals(sampleCart, cart.held.value)
        viewModel.onAction(Action.ChooseCard(sampleCard))
        assertEquals(Step.Card, viewModel.now().step)
        viewModel.onAction(Action.Pay)
        verifySuspend { payments.pay(Money(7496), PaymentMethod.Saved(sampleCard)) }
        assertEquals(1, recording.effects.size)
        assertEquals(2, events.count { it is AppEvent.PaymentSubmitted })
    }

    @Test
    fun `a saved card that is turned down says nothing of the one that is written`() = runViewModelTest {
        paymentsFail(PaymentFailure.Declined)
        val viewModel = atTheCard()
        viewModel.onAction(Action.ChooseCard(sampleCard))
        viewModel.onAction(Action.Pay)
        assertEquals(Step.Declined, viewModel.now().step)
        assertNull(viewModel.now().turnedDown)
        assertNull(viewModel.now().savedCard)
    }

    @Test
    fun `paying at the door asks no bank`() = runViewModelTest {
        paymentsFail(PaymentFailure.Declined)
        val viewModel = atTheCard()
        viewModel.onAction(Action.Pay)
        val recording = viewModel.record(this)
        viewModel.onAction(Action.PayOnDelivery)
        verifySuspend(exactly(1)) { payments.pay(any(), any()) }
        verifySuspend { orders.place(sampleCart, sampleHome, Order.Payment.OnDelivery, sampleCustomer) }
        assertEquals(1, recording.effects.size)
        assertEquals(1, events.count { it is AppEvent.PaymentSubmitted })
    }

    @Test
    fun `no answer is told apart from no connection`() = runViewModelTest {
        paymentsFail(PaymentFailure.Unanswered, PaymentFailure.Offline)
        val viewModel = atTheCard()
        viewModel.onAction(Action.Pay)
        assertEquals(Step.Unanswered, viewModel.now().step)
        assertIs<PaymentUnansweredException>(failures.single())
        viewModel.onAction(Action.Pay)
        assertTrue(viewModel.now().isOffline)
        assertEquals(Step.Card, viewModel.now().step, "nothing was sent: the card is still there to pay with")
        viewModel.onAction(Action.Pay)
        assertFalse(viewModel.now().isOffline)
    }

    @Test
    fun `a card that is wrong is not sent and is told once it was tried`() = runViewModelTest {
        val viewModel = atTheCard()
        viewModel.onAction(Action.SetCard(CardDraft(number = "4000", expiry = "0224", code = "1")))
        assertTrue(viewModel.now().toldCardFaults.isEmpty(), "a card that is still written is not found fault with")
        viewModel.onAction(Action.Pay)
        val told = setOf(Fault.NumberIsShort, Fault.ExpiryIsPast, Fault.CodeIsShort)
        assertEquals(told, viewModel.now().toldCardFaults)
        viewModel.onAction(Action.SetCard(TestCard.Ready))
        assertTrue(viewModel.now().toldCardFaults.isEmpty())
        verifySuspend(exactly(0)) { payments.pay(any(), any()) }
    }

    @Test
    fun `a real card's number is told at once and never sent`() = runViewModelTest {
        val viewModel = atTheCard()
        viewModel.onAction(Action.SetCard(TestCard.Ready.copy(number = "4111000011110000")))
        assertEquals(setOf(Fault.NumberIsNoTestCard), viewModel.now().toldCardFaults)
        viewModel.onAction(Action.Pay)
        assertEquals(Step.Card, viewModel.now().step)
        verifySuspend(exactly(0)) { payments.pay(any(), any()) }
    }

    @Test
    fun `a new address is kept once it is whole and chosen`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.WriteNewAddress)
        viewModel.onAction(Action.KeepAddress)
        assertEquals(AddressDraft.Part.entries.toSet(), viewModel.now().toldAddressFaults)
        val draft = AddressDraft("Summer house", "12 Plane Street", "Sampleton", "00001")
        viewModel.onAction(Action.SetAddress(draft))
        assertTrue(viewModel.now().toldAddressFaults.isEmpty())
        viewModel.onAction(Action.KeepAddress)
        assertEquals(Step.Address, viewModel.now().step)
        assertEquals("Summer house", viewModel.now().book.chosen?.name)
        viewModel.onAction(Action.WriteNewAddress)
        assertEquals(AddressDraft(), viewModel.now().address)
        viewModel.onAction(Action.Back)
        assertEquals(Step.Address, viewModel.now().step)
    }

    @Test
    fun `leaving asks first where a card was written and forgets it`() = runViewModelTest {
        val viewModel = atTheCard()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Back)
        assertEquals(Step.Address, viewModel.now().step, "nothing was written, so nothing is asked")
        assertFalse(viewModel.now().hasWayBack)
        viewModel.onAction(Action.ToCard)
        viewModel.onAction(Action.SetCard(TestCard.Ready.copy(number = "4242")))
        viewModel.onAction(Action.Back)
        assertTrue(viewModel.now().asksToLeave)
        viewModel.onAction(Action.Stay)
        assertFalse(viewModel.now().asksToLeave)
        assertEquals("4242", viewModel.now().card.number)
        viewModel.onAction(Action.Back)
        viewModel.onAction(Action.Leave)
        assertEquals(TestCard.Ready, viewModel.now().card)
        assertEquals(Step.Address, viewModel.now().step)
        assertEquals(listOf<Effect>(Effect.Cart), recording.effects)
    }

    @Test
    fun `the way to the orders forgets the checkout too`() = runViewModelTest {
        paymentsFail(PaymentFailure.Unanswered)
        val viewModel = atTheCard()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Pay)
        viewModel.onAction(Action.ToOrders)
        assertEquals(listOf<Effect>(Effect.Orders), recording.effects)
        assertEquals(Step.Address, viewModel.now().step)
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
