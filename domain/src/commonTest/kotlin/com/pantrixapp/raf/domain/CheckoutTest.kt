package com.pantrixapp.raf.domain

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

private val Lamp = ProductId(47)
private val Mug = ProductId(49)
private val Board = ProductId(53)

private fun december(day: Int): Instant = Instant.parse("2026-12-${twoDigits(day)}T12:00:00Z")

class ChangedCartTest {
    @Test
    fun `what was taken out goes back to its place`() {
        val (without, removed) = sampleCart.removing(Mug)
        assertEquals(listOf(Lamp, Board), without.lines.map { it.id })
        assertEquals(sampleCart, without.puttingBack(removed!!))
        // The place is gone too, or the same product has come in meanwhile.
        assertEquals(listOf(Mug), Cart().puttingBack(removed).lines.map { it.id })
        val again = without.adding(sampleBought[1], 5).cart
        assertEquals(again, again.puttingBack(removed))
        assertNull(without.removing(Mug).answer)
    }

    @Test
    fun `what was bought goes out and what came in since stays`() {
        assertTrue(sampleCart.without(sampleCart).isEmpty)
        val pot = sampleShelf[1]
        val since = sampleCart.adding(sampleBought[1], 2).cart.adding(pot, 1).cart
        val left = listOf(Cart.Line(Mug, sampleBought[1].price, 2), Cart.Line(pot.id, pot.price, 1))
        assertEquals(left, since.without(sampleCart).lines)
        assertEquals(sampleCart, sampleCart.without(Cart()))
    }

    @Test
    fun `a quantity is at least one`() {
        assertEquals(5, sampleCart.withQuantity(Mug, 5).quantityOf(Mug))
        assertEquals(1, sampleCart.withQuantity(Mug, 0).quantityOf(Mug))
        assertEquals(sampleCart, sampleCart.withQuantity(ProductId(1), 3))
    }

    @Test
    fun `the cart is brought to what the shop has`() {
        val shop = listOf(sampleProduct(47, cents = 3999, stock = 9), sampleProduct(49, cents = 599, stock = 1))
        val (fitted, shortages) = sampleCart.fittedTo((shop + sampleProduct(53, stock = 0)).associateBy { it.id })
        assertEquals(listOf(Cart.Line(Lamp, Money(3999), 1), Cart.Line(Mug, Money(599), 1)), fitted.lines)
        assertEquals(listOf(Cart.Shortage(Mug, wanted = 2, left = 1), Cart.Shortage(Board, 1, left = 0)), shortages)
        assertEquals(CartChange(sampleCart, emptyList()), sampleCart.fittedTo(emptyMap()))
    }
}

class BillTest {
    @Test
    fun `nothing is taken for bringing fifty dollars and more`() {
        val taken = mapOf(4999 to 499, 5000 to 0, 7496 to 0)
        taken.forEach { (cents, shipping) ->
            val bill = Bill(Cart(listOf(Cart.Line(Lamp, Money(cents), 1))))
            assertEquals(Money(shipping), bill.shipping)
            assertEquals(Money(cents + shipping), bill.total)
        }
        assertEquals(Money.Zero, Bill(Cart()).total)
        assertEquals(4, Bill(sampleCart).count)
    }
}

class AddressDraftTest {
    private val whole = AddressDraft(" Summer house ", "12 Plane Street ", "Sampleton", "00001")

    @Test
    fun `every part is asked for`() {
        assertEquals(AddressDraft.Part.entries.toSet(), AddressDraft(name = " ").faults)
        assertTrue(whole.faults.isEmpty())
        listOf("0001", "000001", "0000a", "٠٠٠٠١").forEach {
            assertEquals(setOf(AddressDraft.Part.Postcode), whole.copy(postcode = it).faults)
        }
    }

    @Test
    fun `it comes to one line`() {
        val address = whole.toAddress("a")
        assertEquals(Address("a", Address.Kind.Other, "Summer house", "12 Plane Street, Sampleton 00001"), address)
    }
}

class CardDraftTest {
    private val day = december(26)

    @Test
    fun `the card the form comes with is right`() = assertTrue(TestCard.Ready.faults(day).isEmpty())

    @Test
    fun `a real card's number is not taken`() {
        val real = TestCard.Ready.copy(number = "4111000011110000")
        assertEquals(setOf(CardDraft.Fault.NumberIsNoTestCard), real.faults(day))
        listOf("4242424242424242", "5555555555554444", TestCard.DECLINED).forEach {
            assertTrue(TestCard.Ready.copy(number = it).faults(day).isEmpty())
        }
    }

    @Test
    fun `each part tells what is wrong with it`() {
        val faults = CardDraft(number = "4000", expiry = "0224", code = "1").faults(day)
        val told = setOf(CardDraft.Fault.NumberIsShort, CardDraft.Fault.ExpiryIsPast, CardDraft.Fault.CodeIsShort)
        assertEquals(told, faults)
        assertTrue(CardDraft.Fault.ExpiryIsNoMonth in CardDraft().faults(day))
    }

    @Test
    fun `a card is good to the last day of its month`() {
        val isPast = mapOf("1226" to false, "1126" to true, "0127" to false, "1225" to true)
        isPast.forEach { (digits, past) ->
            assertEquals(past, CardExpiry.of(digits)?.isPast(december(31), TimeZone.UTC))
        }
    }

    @Test
    fun `what is no month is not read as one`() {
        listOf("1330", "0030", "123", "ab30").forEach { assertNull(CardExpiry.of(it)) }
        assertEquals("0829", CardExpiry(month = 8, year = 2029).digits)
    }

    @Test
    fun `the number is in nothing that is written of a card`() {
        assertFalse("40000000" in PaymentMethod.Card(TestCard.Ready).toString())
        assertEquals(Order.Payment.Card("0002"), PaymentMethod.Card(TestCard.Ready).kept)
    }
}

class OrderTest {
    @Test
    fun `it is at the door in three working days`() {
        // The 26th is a Saturday.
        mapOf(26 to 30, 27 to 30, 21 to 24, 24 to 29, 25 to 30).forEach { (placed, arrives) ->
            assertEquals(LocalDate(2026, 12, arrives), Order.arrival(december(placed), TimeZone.UTC))
        }
    }

    @Test
    fun `the orders of a day are counted from one`() {
        assertEquals("RF-2612-01", Order.number(december(26), emptyList(), TimeZone.UTC))
        val before = listOf("RF-2612-09", "RF-2612-01", "RF-2512-11")
        assertEquals("RF-2612-10", Order.number(december(26), before, TimeZone.UTC))
    }
}

class CheckCartTest {
    private val cart = HeldCart(sampleCart)
    private val products = mock<ProductRepository>()

    private fun answer(source: Origin) {
        val shop = listOf(sampleBought[0], sampleBought[1].copy(stock = 1), sampleBought[2])
        ProductCategory.entries.forEach { category ->
            everySuspend { products.products(category) } returns
                Outcome.Success(Fetched(shop.filter { it.category == category }, source))
        }
    }

    @Test
    fun `the cart is brought to today's stock`() = runTest {
        answer(Origin.Server)
        val answer = (CheckCart(cart, products)() as Outcome.Success).value
        assertEquals(listOf(Cart.Shortage(Mug, wanted = 2, left = 1)), answer.shortages)
        assertEquals(1, cart.held.quantityOf(Mug))
    }

    @Test
    fun `an older copy says nothing about the stock`() = runTest {
        answer(Origin.Device(ShopFailure.Offline))
        val answer = (CheckCart(cart, products)() as Outcome.Success).value
        assertTrue(answer.shortages.isEmpty())
        assertEquals(3, answer.products.size)
        assertEquals(sampleCart, cart.held)
    }
}

class PlaceOrderTest {
    private val inTheShop = MutableStateFlow<Customer?>(sampleCustomer)
    private val session = mock<SessionRepository> { every { customers } returns inTheShop }
    private val cart = HeldCart(sampleCart)
    private val payments = mock<PaymentRepository>()
    private val orders = mock<OrderRepository> {
        everySuspend { place(any(), any(), any(), any()) } returns sampleOrder
    }
    private val card = PaymentMethod.Card(TestCard.Ready)
    private val placeOrder = PlaceOrder(session, cart, payments, orders)

    @Test
    fun `the bank is paid the order kept and the cart emptied`() = runTest {
        everySuspend { payments.pay(any(), any()) } returns Outcome.Success(Unit)
        assertEquals(Outcome.Success(sampleOrder), placeOrder(sampleCart, sampleHome, card))
        verifySuspend { payments.pay(Money(7496), card) }
        verifySuspend { orders.place(sampleCart, sampleHome, Order.Payment.Card("0002"), sampleCustomer) }
        assertTrue(cart.held.isEmpty)
    }

    @Test
    fun `without the bank's yes nothing is ordered and the cart stays`() = runTest {
        PaymentFailure.entries.forEach { failure ->
            everySuspend { payments.pay(any(), any()) } returns Outcome.Failed(failure)
            assertEquals(Outcome.Failed(failure), placeOrder(sampleCart, sampleHome, card))
        }
        verifyNoMoreCalls(orders)
        assertEquals(sampleCart, cart.held)
    }

    @Test
    fun `what is paid at the door asks no bank`() = runTest {
        placeOrder(sampleCart, sampleHome, PaymentMethod.OnDelivery)
        verifyNoMoreCalls(payments)
        verifySuspend { orders.place(sampleCart, sampleHome, Order.Payment.OnDelivery, sampleCustomer) }
    }

    @Test
    fun `a page that is closed does not stop a payment and what came in meanwhile stays`() = runTest {
        val bank = CompletableDeferred<Unit>()
        everySuspend { payments.pay(any(), any()) } calls {
            bank.await()
            Outcome.Success(Unit)
        }
        val page = launch { placeOrder(sampleCart, sampleHome, card) }
        testScheduler.runCurrent()
        val pot = sampleShelf[1]
        cart.held = cart.held.adding(pot, 1).cart
        val closing = launch { page.cancelAndJoin() }
        bank.complete(Unit)
        closing.join()
        verifySuspend(exactly(1)) { orders.place(any(), any(), any(), any()) }
        assertEquals(listOf(pot.id), cart.held.lines.map { it.id })
    }

    @Test
    fun `an order is of whoever paid for it also where they leave before the bank answers`() = runTest {
        everySuspend { payments.pay(any(), any()) } calls {
            inTheShop.value = null
            Outcome.Success(Unit)
        }
        placeOrder(sampleCart, sampleHome, card)
        verifySuspend { orders.place(sampleCart, sampleHome, Order.Payment.Card("0002"), sampleCustomer) }
        assertEquals(sampleCustomer, cart.whose)
    }
}

class LoadOrderedProductsTest {
    private val products = mock<ProductRepository>()
    private val load = LoadOrderedProducts(products)

    @Test
    fun `the products are read from the shelves and one that has left them is left out`() = runTest {
        val left = sampleBought.filter { it.id != Mug }
        // The device's copy is as good: what they are called and look like has not changed.
        ProductCategory.entries.forEach { category ->
            everySuspend { products.products(category) } returns Outcome.Success(
                Fetched(left.filter { it.category == category }, Origin.Device(ShopFailure.Offline))
            )
        }
        assertEquals(Outcome.Success(left), load(sampleOrder))
        everySuspend { products.products(ProductCategory.Kitchen) } returns Outcome.Failed(ShopFailure.Server)
        assertEquals(Outcome.Failed(ShopFailure.Server), load(sampleOrder))
    }

    @Test
    fun `the shelf's own are given at once where all of them were on it`() {
        sampleBought.forEach { product -> every { products.listed(product.id) } returns product }
        assertEquals(sampleBought, load.listed(sampleOrder))
        every { products.listed(Mug) } returns null
        assertNull(load.listed(sampleOrder))
    }
}

/** A cart in memory. */
private class HeldCart(var held: Cart) : CartRepository {
    /** Whose cart was paid for. */
    var whose: Customer? = null
    override val carts get() = error("Nobody follows it")

    override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
        change(held).also { held = it.cart }

    override suspend fun takeOut(bought: Cart, owner: Customer?) {
        held = held.without(bought)
        whose = owner
    }
}
