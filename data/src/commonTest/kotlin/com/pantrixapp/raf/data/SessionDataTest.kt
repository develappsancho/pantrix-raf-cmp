package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleProduct
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** Signing in, and what each customer keeps, over a server in memory. */
class SessionDataTest {
    private val own = MemoryStore()
    private val secrets = MemoryStore()
    private var isConnected = true
    private val asked = mutableListOf<Asked>()
    private val answers = mutableMapOf(
        "/users/1" to (200 to """{"id":1,"username":"emilys","password":"hush-hush"}"""),
        "/users/3" to (200 to """{"id":3,"username":"sophiab","password":"hush-hush"}"""),
        "/auth/login" to (200 to """{"accessToken":"key-a1","refreshToken":"key-r1"}"""),
        "/auth/me" to (200 to """{"id":1}""")
    )

    private class Asked(val path: String, val key: String?, val body: String)

    private val engine = MockEngine { request ->
        val path = request.url.encodedPath
        asked += Asked(path, request.headers[HttpHeaders.Authorization], request.body.toByteArray().decodeToString())
        if (!isConnected) throw IOException("There is no connection")
        val (code, body) = answers[path] ?: (200 to "{}")
        respond(body, HttpStatusCode.fromValue(code), headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** Another start of the app each time: only what is on the device is left of the one before. */
    private fun shop(language: AppLanguage = AppLanguage.Turkish) = ShopData(
        server = ShopServer(HttpClients.shop("https://shop.example.test", { "tr" }, engine)) { isConnected },
        stores = ShopStores(copies = MemoryStore(), store = own, secrets = secrets),
        language = { language },
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        shared = { SAMPLES },
        now = { Instant.parse("2026-12-26T12:00:00Z") }
    )

    private suspend fun ShopData.customer(): Customer? = session.customers.first()

    private suspend fun ShopData.held() = cart.carts.first()

    private suspend fun ShopData.put(product: Product, quantity: Int) =
        cart.change { CartChange(it.adding(product, quantity).cart, Unit) }

    private fun lastAsked(path: String) = asked.last { it.path == path }

    @Test
    fun no_one_is_signed_in_at_first_and_the_samples_may_be() = runTest {
        val shop = shop()
        assertNull(shop.customer())
        assertEquals(listOf("EJ", "SB"), shop.session.samples().map { it.initials })
        assertTrue(shop.session.samples().all { it.username == null })
    }

    @Test
    fun the_password_comes_from_the_server_and_is_kept_nowhere_and_the_keys_are_among_the_secrets_alone() = runTest {
        val shop = shop()
        val emily = shop.session.samples().first()
        assertEquals(Outcome.Success(Unit), shop.session.signIn(emily))
        val customer = emily.copy(username = "emilys")
        assertEquals(customer, shop.customer())
        val sent = """{"username":"emilys","password":"hush-hush","expiresInMins":60}"""
        assertEquals(sent, lastAsked("/auth/login").body)
        assertTrue("key-a1" in assertNotNull(secrets.kept["session"]))
        (own.kept + secrets.kept).forEach { (name, text) -> assertFalse("hush-hush" in text, "$name has the password") }
        own.kept.forEach { (name, text) -> assertFalse("key-" in text, "$name has a key") }
        assertEquals(customer, shop().customer(), "another start of the app")
    }

    @Test
    fun where_the_server_does_not_let_one_in_no_one_is() = runTest {
        val shop = shop()
        val emily = shop.session.samples().first()
        mapOf(500 to ShopFailure.Server, 503 to ShopFailure.Unavailable).forEach { (code, failure) ->
            answers["/auth/login"] = code to "{}"
            assertEquals(Outcome.Failed(failure), shop.session.signIn(emily))
        }
        isConnected = false
        assertEquals(Outcome.Failed(ShopFailure.Offline), shop.session.signIn(emily))
        assertNull(shop.customer())
        assertTrue(secrets.kept.isEmpty())
    }

    @Test
    fun a_sign_in_whose_time_is_over_is_renewed() = runTest {
        val shop = shop()
        shop.session.signIn(shop.session.samples().first())
        shop.session.confirm()
        assertEquals("Bearer key-a1", lastAsked("/auth/me").key)
        answers["/auth/me"] = 401 to "{}"
        answers["/auth/refresh"] = 200 to """{"accessToken":"key-a2","refreshToken":"key-r2"}"""
        shop.session.confirm()
        assertEquals("""{"refreshToken":"key-r1","expiresInMins":60}""", lastAsked("/auth/refresh").body)
        answers["/auth/me"] = 200 to """{"id":1}"""
        shop.session.confirm()
        assertEquals("Bearer key-a2", lastAsked("/auth/me").key)
        assertEquals(1, shop.customer()?.id)
    }

    @Test
    fun one_that_cannot_be_renewed_ends_and_one_the_server_is_only_too_busy_for_does_not() = runTest {
        // 429 is no refusal: the server is asked too often.
        mapOf(500 to false, 429 to false, 403 to true).forEach { (code, ends) ->
            val shop = shop()
            shop.session.signIn(shop.session.samples().first())
            answers["/auth/me"] = 401 to "{}"
            answers["/auth/refresh"] = code to "{}"
            shop.session.confirm()
            assertEquals(ends, shop.customer() == null, "$code")
            assertEquals(ends, secrets.kept.isEmpty(), "$code")
        }
    }

    @Test
    fun a_guests_cart_goes_along_to_who_signs_in_and_theirs_waits_for_them() = runTest {
        val shop = shop()
        val emily = shop.session.samples().first()
        shop.put(sampleProduct(47), quantity = 1)
        shop.session.signIn(emily)
        shop.put(sampleProduct(49), quantity = 2)
        assertEquals(3, shop.held().count)
        shop.session.signOut()
        assertTrue(shop.held().isEmpty)
        assertTrue(secrets.kept.isEmpty())
        val later = shop()
        assertTrue(later.held().isEmpty)
        later.session.signIn(emily)
        assertEquals(3, later.held().count)
        assertEquals(3, shop().held().count, "her cart is there as the app is opened again")
    }

    @Test
    fun a_cart_that_was_never_looked_at_is_a_guests_all_the_same_as_someone_signs_in() = runTest {
        shop().put(sampleProduct(47), quantity = 1)
        val shop = shop()
        shop.session.signIn(shop.session.samples().first())
        assertEquals(1, shop.held().quantityOf(ProductId(47)))
    }

    @Test
    fun each_customer_comes_with_what_they_are_like() = runTest {
        val shop = shop()
        val (emily, sophia) = shop.session.samples()
        assertEquals(listOf(2, 0), listOf(emily, sophia).map { shop.orders.countOf(it) })
        shop.session.signIn(emily)
        val orders = shop.orders.orders.first()
        assertEquals(listOf(1, 2), orders.map { it.bill.count }, "the latest first")
        assertEquals(listOf("Örnek ev", "Örnek iş"), orders.map { it.address.name })
        assertEquals(2, orders.map { it.id }.toSet().size)
        // The one who leaves the cart halfway has something in it.
        shop.session.signIn(sophia)
        assertEquals(3, shop.held().count)
    }

    @Test
    fun an_order_is_its_customers_alone() = runTest {
        val shop = shop()
        val (emily, sophia) = shop.session.samples()
        shop.session.signIn(sophia)
        val order = shop.orders.place(sampleCart, Written, Order.Payment.OnDelivery, sophia)
        assertEquals(order, shop.orders.order(order.id))
        assertEquals(listOf(2, 1), listOf(emily, sophia).map { shop.orders.countOf(it) })
        shop.session.signOut()
        assertEquals(emptyList(), shop.orders.orders.first())
        assertNull(shop.orders.order(order.id))
    }

    @Test
    fun an_order_and_the_cart_it_was_paid_from_are_theirs_who_paid_also_after_they_have_left() = runTest {
        val shop = shop()
        val emily = shop.session.samples().first()
        shop.session.signIn(emily)
        shop.put(sampleProduct(47), quantity = 1)
        val bought = shop.held()
        shop.put(sampleProduct(49), quantity = 2)
        shop.session.signOut()
        shop.put(sampleProduct(47), quantity = 3)
        // The bank says yes now.
        val order = shop.orders.place(bought, Written, Order.Payment.OnDelivery, emily)
        shop.cart.takeOut(bought, emily)
        assertEquals(emptyList(), shop.orders.orders.first(), "a guest's")
        assertEquals(3, shop.held().count, "a guest's")
        listOf(shop, shop()).forEach { later ->
            later.session.signIn(emily)
            assertEquals(order, later.orders.orders.first().first())
            assertEquals(3, later.orders.orders.first().size)
        }
        assertEquals(3, shop.held().quantityOf(ProductId(47)), "a guest's went along, and hers was bought")
        assertEquals(2, shop.held().quantityOf(ProductId(49)))
    }

    @Test
    fun an_order_that_was_kept_has_the_shops_addresses_in_the_language_of_today() = runTest {
        val shop = shop()
        val emily = shop.session.samples().first()
        shop.session.signIn(emily)
        shop.orders.place(sampleCart, Written, Order.Payment.OnDelivery, emily)
        val later = shop(AppLanguage.English)
        val names = later.orders.orders.first().map { it.address.name }
        assertEquals(listOf("Yazlık", "Sample home", "Sample work"), names, "one that was written stays as it was")
        assertEquals("Sample home", later.orders.order(later.orders.orders.first()[1].id)?.address?.name)
    }

    @Test
    fun nothing_is_measured_before_the_person_says_so_and_what_is_set_is_there_for_the_next_start() = runTest {
        val preferences = shop().preferences
        assertEquals(Preferences(), preferences.preferences.filterNotNull().first())
        preferences.change { it.copy(appearance = Appearance.Dark) }
        preferences.change { it.answered(allowsMeasuring = true) }
        val set = Preferences(Appearance.Dark, allowsMeasuring = true)
        assertEquals(set, preferences.preferences.first { it == set })
        assertEquals(set, shop().preferences.preferences.filterNotNull().first())
    }
}
