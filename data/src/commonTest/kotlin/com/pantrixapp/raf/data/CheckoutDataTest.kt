package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.CardExpiry
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleHome
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

private val Amount = Money(7496)

/** The addresses, the bank and the orders, over a server in memory. */
class CheckoutDataTest {
    private val own = MemoryStore()
    private val asked = Channel<Pair<String, String>>(Channel.UNLIMITED)
    private var isConnected = true

    /** The shop's server names a status in its address, and answers with it. */
    private val byTheStatusAsked: MockRequestHandler = { request ->
        asked.send(request.url.encodedPath to request.body.toByteArray().decodeToString())
        val status = request.url.encodedPath.substringAfterLast('/').toIntOrNull() ?: 201
        respond("{}", HttpStatusCode.fromValue(status), headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** Another start of the app each time: only what is on the device is left of the one before. */
    private fun shop(
        language: AppLanguage = AppLanguage.Turkish,
        answer: MockRequestHandler = byTheStatusAsked
    ): ShopData {
        val client = HttpClients.shop("https://shop.example.test", { language.tag }, MockEngine(answer))
        return ShopData(
            server = ShopServer(client) { isConnected },
            stores = ShopStores(copies = MemoryStore(), store = own, secrets = MemoryStore()),
            language = { language },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            shared = { SAMPLES },
            now = { Instant.parse("2026-12-26T12:00:00Z") }
        )
    }

    private suspend fun ShopData.book(): AddressBook = addresses.books.first()

    @Test
    fun the_shop_comes_with_sample_addresses_in_its_language_the_first_one_chosen() = runTest {
        val book = shop().book()
        assertEquals(listOf("Örnek ev", "Örnek iş"), book.addresses.map { it.name })
        assertEquals(book.addresses[0], book.chosen)
        assertEquals("Sample home", shop(AppLanguage.English).book().chosen?.name)
    }

    @Test
    fun a_new_address_is_chosen_and_both_are_there_for_the_next_start_in_another_language() = runTest {
        val shop = shop()
        shop.addresses.add(AddressDraft("Yazlık", "Çınar Sokak 12", "Örnekşehir", "00001"))
        assertEquals("Yazlık", shop.book().chosen?.name)
        val next = shop(AppLanguage.English)
        assertEquals(listOf("Sample home", "Sample work", "Yazlık"), next.book().addresses.map { it.name })
        assertEquals("Çınar Sokak 12, Örnekşehir 00001", next.book().chosen?.line)
        next.addresses.choose("work")
        assertEquals("work", shop().book().chosen?.id)
    }

    @Test
    fun a_test_card_is_sent_with_what_is_paid() = runTest {
        assertEquals(Outcome.Success(Unit), shop().payments.pay(Amount, PaymentMethod.Card(TestCard.Ready)))
        val card = """{"number":"4000000000000002","expiry":"1230","cvv":"123"}"""
        assertEquals("/http/200" to """{"amount":74.96,"currency":"USD","card":$card}""", asked.receive())
    }

    @Test
    fun of_a_saved_card_only_its_name_in_the_shop_is_sent() = runTest {
        val shop = shop()
        val saved = shop.payments.savedCards().single()
        assertEquals("1200" to CardExpiry(month = 8, year = 2029), saved.lastFour to saved.expiry)
        shop.payments.pay(Amount, PaymentMethod.Saved(saved))
        assertEquals("""{"amount":74.96,"currency":"USD","savedCard":"1200"}""", asked.receive().second)
    }

    @Test
    fun a_card_that_is_turned_down_is_known_from_then_on_and_its_number_is_kept_nowhere() = runTest {
        val written = PaymentMethod.Card(TestCard.Ready.copy(number = TestCard.DECLINED))
        assertEquals(Outcome.Failed(PaymentFailure.Declined), shop().payments.pay(Amount, written))
        assertEquals("/http/402", asked.receive().first)
        val cards = shop().payments.savedCards()
        assertEquals(listOf("1200" to false, "9995" to true), cards.map { it.lastFour to it.wasDeclined })
        assertTrue(own.kept.isNotEmpty())
        own.kept.forEach { (name, text) -> assertFalse(TestCard.DECLINED in text, "$name has the card's number") }

        // As one the shop knows it is good again.
        shop().payments.pay(Amount, PaymentMethod.Saved(cards.last()))
        assertFalse(shop().payments.savedCards().last().wasDeclined)
    }

    @Test
    fun a_card_that_is_good_at_once_is_not_kept() = runTest {
        shop().payments.pay(Amount, PaymentMethod.Card(TestCard.Ready))
        assertEquals(listOf("1200"), shop().payments.savedCards().map { it.lastFour })
    }

    @Test
    fun a_payment_that_never_left_is_told_apart_from_one_that_may_have_been_taken() = runTest {
        suspend fun pay(answer: MockRequestHandler) =
            shop(answer = answer).payments.pay(Amount, PaymentMethod.Card(TestCard.Ready))

        val unanswered = Outcome.Failed(PaymentFailure.Unanswered)
        assertEquals(unanswered, pay { respond("", HttpStatusCode.InternalServerError) })
        assertEquals(unanswered, pay { throw IOException("The connection was closed") })
        assertEquals(
            unanswered,
            pay {
                isConnected = false
                throw IOException("The connection went once the payment was on its way")
            }
        )
        assertEquals(Outcome.Failed(PaymentFailure.Offline), pay { throw IOException("There is no way out") })
    }

    @Test
    fun orders_are_numbered_and_kept_and_the_server_is_told_of_each() = runTest {
        val first = shop().orders.place(sampleCart, sampleHome, Order.Payment.Card("0002"))
        assertEquals("RF-2612-01", first.id)
        assertEquals(Amount, first.bill.total)
        val lines = """[{"id":47,"quantity":1},{"id":49,"quantity":2},{"id":53,"quantity":1}]"""
        assertEquals("/carts/add" to """{"userId":1,"products":$lines}""", asked.receive())
        val second = shop().orders.place(sampleCart, sampleHome, Order.Payment.OnDelivery)
        assertEquals("RF-2612-02", second.id)
        assertEquals(listOf(first, second), listOf(first.id, second.id).map { shop().orders.order(it) })
        assertNull(shop().orders.order("RF-2612-03"))
    }

    @Test
    fun a_card_that_is_added_or_deleted_is_so_at_the_next_start_and_its_number_is_kept_nowhere() = runTest {
        val payments = shop().payments
        payments.keep(CardDraft(number = "4242424242424242", expiry = "0831", code = "123"))
        payments.forget("1200")
        assertEquals(listOf("4242"), payments.cards.first().map { it.lastFour })
        assertEquals(listOf("4242"), shop().payments.savedCards().map { it.lastFour })
        own.kept.forEach { (name, text) -> assertFalse("42424" in text, "$name has the card's number") }
    }
}
