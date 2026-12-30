package com.pantrixapp.raf.data

import app.cash.turbine.test
import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.Returns
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.Warranty
import com.pantrixapp.raf.domain.sampleProduct
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val LAMP = """
{"id":47,"title":"Table Lamp","category":"home-decoration","price":49.99,"rating":3.55,"stock":9,"weight":4,
"images":["https://cdn.example.test/lamp.webp"],"dimensions":{"width":8.98,"height":13.41,"depth":5.65},
"warrantyInformation":"3 months warranty","returnPolicy":"90 days return policy",
"reviews":[{"rating":5,"comment":"Excellent quality!","date":"2025-04-30T09:41:02.053Z",
"reviewerName":"Benjamin Foster"},{"rating":2,"comment":"The shade is crooked","date":"2025-04-30T09:41:02.053Z",
"reviewerName":"Sophia Jones"}]}"""

private const val HOME = """
{"products":[{"id":47,"category":"home-decoration","price":49.99,"rating":3.55,"stock":9,
"images":["https://cdn.example.test/lamp.webp"]},{"id":2,"category":"home-decoration","price":1,"rating":1,
"stock":1,"images":["https://cdn.example.test/other.webp"]}],"total":2,"skip":0,"limit":0}"""

private const val TEXTS = """
{"popular":[47],"products":[{"id":47,"tone":"butter","aspect":0.417,
"name":{"en":"Table lamp","tr":"Abajur","ar":"أباجورة"},"summary":{"en":"Warm","tr":"Sıcak","ar":"دافئ"}}],
"reviewWords":{"Excellent quality!":{"tr":"Kalitesi çok iyi!","ar":"جودة ممتازة!"}}}"""

private const val HOME_PATH = "/products/category/home-decoration"
private const val LAMP_PATH = "/products/47"

private class MemoryStore : DocumentStore {
    val kept = mutableMapOf<String, String>()

    override suspend fun <Value : Any> read(name: String, serializer: KSerializer<Value>): Value? =
        kept[name]?.let { Json.decodeFromString(serializer, it) }

    override suspend fun <Value : Any> write(name: String, value: Value, serializer: KSerializer<Value>) {
        kept[name] = Json.encodeToString(serializer, value)
    }
}

/** The shop over a server in memory. */
class ShopDataTest {
    private val copies = MemoryStore()
    private val own = MemoryStore()
    private val answers = mutableMapOf<String, suspend MockRequestHandleScope.() -> HttpResponseData>()
    private val asked = mutableListOf<HttpRequestData>()
    private val toldCart = CompletableDeferred<String>()
    private var isConnected = true

    private val engine = MockEngine { request ->
        asked += request
        if (request.method == HttpMethod.Put) toldCart.complete(request.body.toByteArray().decodeToString())
        answers[request.url.encodedPath]?.invoke(this) ?: respond("", HttpStatusCode.InternalServerError)
    }

    /** Another start of the app each time: only what is on the device is left of the one before. */
    private fun shop(language: () -> AppLanguage = { AppLanguage.Turkish }) = ShopData(
        server = ShopServer(HttpClients.shop("https://shop.example.test", { language().tag }, engine)) { isConnected },
        copies = copies,
        store = own,
        language = language,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        shared = { TEXTS }
    )

    private fun answer(path: String, body: String = "{}", code: Int = 200) {
        val json = headersOf(HttpHeaders.ContentType, "application/json")
        answers[path] = { respond(body, HttpStatusCode.fromValue(code), json) }
    }

    private suspend fun lamp(language: AppLanguage = AppLanguage.Turkish): Product =
        assertIs<Outcome.Success<Fetched<Product>>>(shop { language }.products.product(ProductId(47))).value.value

    @Test
    fun a_product_has_its_name_in_the_apps_language_and_its_price_to_the_cent() = runTest {
        answer(LAMP_PATH, LAMP)
        val lamp = lamp()
        assertEquals("Abajur", lamp.name)
        assertEquals(Money(4999), lamp.price)
        assertEquals(ProductCategory.Home, lamp.category)
        assertEquals(BayTone.Butter, lamp.tone)
        assertEquals(Warranty.Months(3), lamp.facts.warranty)
        assertEquals(Returns.Days(90), lamp.facts.returns)
        assertEquals(8.98, lamp.facts.width)
        assertEquals("أباجورة", lamp(AppLanguage.Arabic).name)
    }

    @Test
    fun a_review_the_servers_phrases_have_is_translated_and_another_stays_as_it_was_written() = runTest {
        answer(LAMP_PATH, LAMP)
        val reviews = lamp().reviews
        assertEquals(listOf("Kalitesi çok iyi!", "The shade is crooked"), reviews.map { it.words })
        assertEquals(listOf("Benjamin Foster", "Sophia Jones"), reviews.map { it.author })
    }

    @Test
    fun a_list_leaves_out_what_the_shop_does_not_sell() = runTest {
        answer(HOME_PATH, HOME)
        val products = assertIs<Outcome.Success<Fetched<List<Product>>>>(shop().products.products(ProductCategory.Home))
        assertEquals(listOf(47), products.value.value.map { it.id.number })
        val question = asked.single()
        assertEquals("0", question.url.parameters["limit"])
        assertEquals("category,price,rating,stock,images", question.url.parameters["select"])
        assertEquals("tr", question.headers[HttpHeaders.AcceptLanguage])
    }

    @Test
    fun a_product_the_shop_does_not_sell_is_not_even_asked_for() = runTest {
        assertEquals(Outcome.Failed(ShopFailure.NotFound), shop().products.product(ProductId(2)))
        assertTrue(asked.isEmpty())
    }

    @Test
    fun where_the_server_is_away_the_last_answer_stands_in_for_it() = runTest {
        val home = ProductCategory.Home
        val ways = listOf<suspend MockRequestHandleScope.() -> HttpResponseData>(
            { respond("", HttpStatusCode.TooManyRequests) },
            { respond("", HttpStatusCode.ServiceUnavailable) },
            { throw IOException("The connection was closed") }
        )
        ways.forEach { away ->
            copies.kept.clear()
            answers[HOME_PATH] = away
            val nothing = shop().products.products(home)
            assertEquals(Outcome.Failed(ShopFailure.Unavailable), nothing, "nothing is kept yet")
            answer(HOME_PATH, HOME)
            shop().products.products(home)
            answers[HOME_PATH] = away
            val kept = shop { AppLanguage.English }.products.products(home)
            val shelf = assertIs<Outcome.Success<Fetched<List<Product>>>>(kept).value
            assertEquals(Origin.Device(ShopFailure.Unavailable), shelf.source)
            assertEquals(listOf("Table lamp"), shelf.value.map { it.name })
        }
        isConnected = false
        val offline = assertIs<Outcome.Success<Fetched<List<Product>>>>(shop().products.products(home)).value
        assertEquals(Origin.Device(ShopFailure.Offline), offline.source)
    }

    @Test
    fun what_the_server_itself_answers_is_told_whatever_is_kept() = runTest {
        answer(LAMP_PATH, LAMP)
        lamp()
        val told = mapOf(500 to ShopFailure.Server, 404 to ShopFailure.NotFound, 401 to ShopFailure.Server)
        told.forEach { (code, failure) ->
            answer(LAMP_PATH, code = code)
            assertEquals(Outcome.Failed(failure), shop().products.product(ProductId(47)))
        }
        answer(LAMP_PATH, """{"id":47}""")
        assertEquals(Outcome.Failed(ShopFailure.Server), shop().products.product(ProductId(47)))
    }

    @Test
    fun a_product_that_was_given_is_known_in_the_language_it_was_given_in() = runTest {
        var language = AppLanguage.Turkish
        val products = shop { language }.products
        assertNull(products.known(ProductId(47)))
        answer(LAMP_PATH, LAMP)
        products.product(ProductId(47))
        assertEquals("Abajur", products.known(ProductId(47))?.name)
        language = AppLanguage.English
        assertNull(products.known(ProductId(47)), "its words are of another language now")
    }

    @Test
    fun the_cart_is_told_to_whoever_follows_it_and_kept_for_the_next_start() = runTest {
        val cart = shop().cart
        cart.carts.test {
            assertTrue(awaitItem().isEmpty)
            assertEquals(2, cart.change { it.adding(sampleProduct(), 2) }.answer)
            assertEquals(2, awaitItem().count)
        }
        shop().cart.carts.test {
            val kept = awaitItem()
            assertEquals(2, kept.quantityOf(ProductId(47)))
            assertEquals(Money(9998), kept.total)
        }
    }

    @Test
    fun the_server_is_told_the_whole_cart_and_need_not_answer() = runTest {
        assertEquals(2, shop().cart.change { it.adding(sampleProduct(), 2) }.cart.count)
        assertEquals("""{"merge":false,"products":[{"id":47,"quantity":2}]}""", toldCart.await())
        assertEquals("/carts/1", asked.last().url.encodedPath)
    }

    @Test
    fun presses_side_by_side_are_all_counted() = runTest {
        val cart = shop().cart
        List(20) { launch(Dispatchers.Default) { cart.change { it.adding(sampleProduct(49, stock = 75), 1) } } }
            .forEach { it.join() }
        cart.carts.test { assertEquals(20, awaitItem().count) }
    }

    @Test
    fun no_one_is_signed_in_at_first() = runTest {
        shop().session.customers.test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }
}

class ProductFactsTest {
    @Test
    fun a_warranty_is_read_out_of_the_servers_words() {
        val read = mapOf(
            "No warranty" to Warranty.None,
            "Lifetime warranty" to Warranty.Lifetime,
            "1 week warranty" to Warranty.Weeks(1),
            "3 months warranty" to Warranty.Months(3),
            "5 year warranty" to Warranty.Years(5),
            "Ask us" to null,
            "" to null
        )
        read.forEach { (words, warranty) -> assertEquals(warranty, warrantyOf(words), words) }
    }

    @Test
    fun a_promise_to_take_back_is_read_in_the_same_way() {
        assertEquals(Returns.None, returnsOf("No return policy"))
        assertEquals(Returns.Days(7), returnsOf("7 days return policy"))
        assertNull(returnsOf("Ask us"))
    }
}
