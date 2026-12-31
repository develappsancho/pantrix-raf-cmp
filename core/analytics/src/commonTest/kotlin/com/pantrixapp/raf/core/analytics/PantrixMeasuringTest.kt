package com.pantrixapp.raf.core.analytics

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PantrixMeasuringTest {
    private val asked = mutableListOf<String>()
    private var server: MeasuringTarget? = MeasuringTarget("https://pantrix.example", "px_test")
    private val emily = KnownCustomer("emilys", kind = "frequent", language = "en")

    private val measuring = PantrixMeasuring(
        object : Sdk {
            override fun begin(server: MeasuringTarget) = told("begin")

            override fun start() = told("start")

            override fun stop() = told("stop")

            override fun belongTo(customer: KnownCustomer?) = told(customer?.id ?: "no one")

            override fun screen(name: String) = told(name)

            private fun told(what: String) {
                asked += what
            }
        }
    ) { server }

    @Test
    fun `only a server on this computer may do without a secure way`() {
        listOf("http://localhost:8099", "http://10.0.2.2:8099/api", "http://127.0.0.1").forEach {
            assertTrue(isOnThisComputer(it), it)
        }
        listOf("http://192.168.1.4:8099", "http://localhost.example.com", "https://pantrix.example").forEach {
            assertFalse(isOnThisComputer(it), it)
        }
    }

    @Test
    fun `the events and what is told with them are called as in the other two projects`() {
        val events = listOf(
            AppEvent.ProductViewed(47),
            AppEvent.AddedToCart(47, quantity = 2),
            AppEvent.CheckoutStarted(products = 3, cents = 7496),
            AppEvent.PaymentSubmitted(cents = 7496),
            AppEvent.OrderCompleted(products = 3, cents = 7496)
        ).associate { it.name to it.values }
        val expected = mapOf(
            "product_viewed" to mapOf("product_id" to 47),
            "add_to_cart" to mapOf("product_id" to 47, "quantity" to 2),
            "checkout_started" to mapOf("products" to 3, "total_cents" to 7496),
            "payment_submitted" to mapOf("total_cents" to 7496),
            "order_completed" to mapOf("products" to 3, "total_cents" to 7496)
        )
        assertEquals(expected, events)
    }

    @Test
    fun `whose it is is told before the first event and which page is shown after it`() = runTest {
        measuring.signedIn(emily)
        measuring.shown(ScreenNames.DISCOVER)
        assertEquals(emptyList(), asked, "nothing before the person allows it")
        measuring.start()
        assertEquals(listOf("begin", "raf-emilys", "start", "Discover"), asked)
        asked.clear()
        measuring.start()
        measuring.shown(ScreenNames.DISCOVER)
        measuring.shown(ScreenNames.CART)
        assertEquals(listOf("Cart"), asked)
    }

    @Test
    fun `who goes while nothing is measured is gone as it is measured again`() = runTest {
        measuring.start()
        measuring.signedIn(emily)
        measuring.stop()
        asked.clear()
        measuring.signedOut()
        measuring.shown(ScreenNames.ACCOUNT)
        assertEquals(emptyList(), asked)
        measuring.start()
        assertEquals(listOf("no one", "start", "Account"), asked, "and the SDK is begun once")
    }

    @Test
    fun `a build with no server measures nothing`() = runTest {
        server = null
        measuring.start()
        measuring.shown(ScreenNames.CART)
        assertEquals(emptyList(), asked)
    }
}
