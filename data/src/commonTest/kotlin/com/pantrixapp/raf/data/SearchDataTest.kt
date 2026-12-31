package com.pantrixapp.raf.data

import app.cash.turbine.test
import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val KITCHEN = "/products/category/kitchen-accessories"
private const val HOME = "/products/category/home-decoration"
private const val SEARCH = "/products/search"

private const val NAMES = """
{"popular":[47,71,54,52,68],"reviewWords":{},"products":[
{"id":47,"tone":"butter","aspect":0.4,"name":{"en":"Table lamp","tr":"Abajur"},"summary":{"en":"","tr":""}},
{"id":52,"tone":"butter","aspect":2.9,"name":{"en":"Carbon steel wok","tr":"Karbon çelik wok"},
"alsoCalled":{"en":"pan","tr":"tava"},"summary":{"en":"","tr":""}},
{"id":54,"tone":"coral","aspect":1.2,"name":{"en":"Citrus squeezer","tr":"Narenciye sıkacağı"},
"summary":{"en":"","tr":""}},
{"id":68,"tone":"sky","aspect":2.4,"name":{"en":"Pan","tr":"Tava"},"summary":{"en":"","tr":""}},
{"id":71,"tone":"sage","aspect":1.6,"name":{"en":"Pot","tr":"Tencere"},"summary":{"en":"","tr":""}}]}"""

/** The orders of a shelf and the search, over a server in memory. */
class SearchDataTest {
    private val copies = MemoryStore()
    private val own = MemoryStore()
    private val asked = mutableListOf<HttpRequestData>()
    private val answers = mutableMapOf(
        KITCHEN to page(71, 68, 52, 54),
        HOME to page(47, category = "home-decoration")
    )
    private val codes = mutableMapOf<String, Int>()
    private var isConnected = true

    private val engine = MockEngine { request ->
        asked += request
        if (!isConnected) throw IOException("There is no connection")
        val path = request.url.encodedPath
        val code = codes[path] ?: if (path in answers) 200 else 500
        respond(
            answers[path].orEmpty(),
            HttpStatusCode.fromValue(code),
            headersOf(HttpHeaders.ContentType, "application/json")
        )
    }

    private fun page(vararg ids: Int, category: String = "kitchen-accessories"): String =
        ids.joinToString(prefix = "{\"products\":[", postfix = "]}") { id ->
            """{"id":$id,"category":"$category","price":9.99,"rating":4,"stock":5,"images":["https://cdn.test/$id"]}"""
        }

    /** Another start of the app each time: only what is on the device is left of the one before. */
    private fun shop(language: AppLanguage = AppLanguage.English) = ShopData(
        server = ShopServer(HttpClients.shop("https://shop.example.test", { language.tag }, engine)) { isConnected },
        stores = ShopStores(copies, own, secrets = MemoryStore()),
        language = { language },
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        shared = { name -> if (name == "products.json") NAMES else SAMPLES }
    )

    private fun words(typed: String) = assertNotNull(SearchWords.of(typed))

    private suspend fun ShopData.found(typed: String): Fetched<List<Product>> =
        assertIs<Outcome.Success<Fetched<List<Product>>>>(products.search(words(typed))).value

    private suspend fun ShopData.readShelves() = ProductCategory.entries.forEach { products.products(it) }

    private fun Fetched<List<Product>>.numbers() = value.map { it.id.number }

    @Test
    fun the_server_is_asked_for_the_order_and_for_none_where_the_order_is_the_shops_own() = runTest {
        ProductOrder.entries.forEach { shop().products.products(ProductCategory.Kitchen, it) }
        val orders = asked.map { it.url.parameters["sortBy"] to it.url.parameters["order"] }
        val expected = listOf(null to null, "price" to "asc", "price" to "desc", "rating" to "desc", "title" to "asc")
        assertEquals(expected, orders)
        assertEquals("0", asked.first().url.parameters["limit"])
    }

    @Test
    fun what_someone_waits_for_is_kept_until_it_is_there_again() = runTest {
        shop().awaited.run { listOf(47, 49).forEach { add(ProductId(it)) } }
        assertEquals(setOf(ProductId(47), ProductId(49)), shop().awaited.products.first())
        shop().awaited.remove(ProductId(47))
        assertEquals(setOf(ProductId(49)), shop().awaited.products.first())
    }

    @Test
    fun each_product_has_its_place_in_the_shops_own_order() = runTest {
        val shelf = assertIs<Outcome.Success<Fetched<List<Product>>>>(shop().products.products(ProductCategory.Kitchen))
        assertEquals(listOf(71, 54, 52, 68), shelf.value.value.sortedBy { it.rank }.map { it.id.number })
    }

    @Test
    fun the_server_is_asked_in_the_apps_language_and_what_another_shop_sells_is_left_out() = runTest {
        answers[SEARCH] = page(68, 101)
        shop(AppLanguage.Turkish).run {
            readShelves()
            assertEquals(setOf(68, 52), found("tava").numbers().toSet(), "once each, and by what else it is called")
        }
        val question = asked.last()
        assertEquals("tava", question.url.parameters["q"])
        assertEquals("0", question.url.parameters["limit"])
        assertEquals("tr", question.headers[HttpHeaders.AcceptLanguage])
    }

    @Test
    fun a_name_the_server_does_not_know_is_found_too() = runTest {
        answers[SEARCH] = page()
        assertEquals(listOf(54), shop(AppLanguage.Turkish).found("sikacagi").numbers(), "with no shelf read yet")
        val before = asked.size
        assertEquals(listOf(54), shop().found("citrus").numbers())
        assertEquals(before + 1, asked.size, "the shelves are on the device now")
        assertEquals(emptyList(), shop().found("bicycle").numbers())
    }

    @Test
    fun with_no_connection_the_search_goes_through_what_the_device_kept() = runTest {
        isConnected = false
        assertEquals(Outcome.Failed(ShopFailure.Offline), shop().products.search(words("pan")), "nothing is kept yet")
        isConnected = true
        shop().readShelves()
        isConnected = false
        val found = shop().found("pan")
        assertEquals(setOf(68, 52), found.numbers().toSet())
        assertEquals(Origin.Device(ShopFailure.Offline), found.source)
    }

    @Test
    fun where_the_server_is_away_what_the_device_kept_is_looked_through_and_where_it_fails_that_is_told() = runTest {
        shop().readShelves()
        codes[SEARCH] = 503
        val found = shop().found("pan")
        assertEquals(setOf(68, 52), found.numbers().toSet())
        assertEquals(Origin.Device(ShopFailure.Unavailable), found.source)
        codes[SEARCH] = 500
        assertEquals(Outcome.Failed(ShopFailure.Server), shop().products.search(words("pan")))
    }

    @Test
    fun the_last_five_searches_are_kept_and_the_same_one_once() = runTest {
        val shop = shop()
        shop.searches.searches.test {
            assertEquals(emptyList(), awaitItem())
            shop.searches.add(words("pan"))
            assertEquals(listOf("pan"), awaitItem())
        }
        listOf("wok", "PAN ", "mug", "lamp", "pot", "tray").forEach { shop.searches.add(words(it)) }
        assertEquals(listOf("tray", "pot", "lamp", "mug", "PAN"), shop().searches.searches.first())
        shop.searches.clear()
        assertEquals(emptyList(), shop().searches.searches.first())
        assertTrue(asked.isEmpty(), "what is looked for is told to no one")
    }
}
