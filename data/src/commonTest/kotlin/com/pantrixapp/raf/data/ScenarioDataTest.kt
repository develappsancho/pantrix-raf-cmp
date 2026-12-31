package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.MeasuringServer
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.TestCard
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What is set in the stockroom, and that it happens in the shop, over a server in memory. */
class ScenarioDataTest {
    private val own = MemoryStore()
    private val secrets = MemoryStore()
    private val asked = mutableListOf<Asked>()

    private class Asked(val path: String, val delay: String?, val body: String)

    private val engine = MockEngine { request ->
        val path = request.url.encodedPath
        asked += Asked(path, request.url.parameters["delay"], request.body.toByteArray().decodeToString())
        val body = when {
            path.startsWith("/products") -> """{"products":[]}"""
            path.startsWith("/users") -> """{"username":"emilys","password":"hush-hush"}"""
            path.startsWith("/auth") -> """{"accessToken":"a","refreshToken":"r"}"""
            else -> "{}"
        }
        // An address that names a status answers with it.
        val status = path.substringAfter("/http/", "200").toInt()
        respond(body, HttpStatusCode.fromValue(status), headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** Another start of the app each time: only what is on the device is left of the one before. */
    private fun shop(language: AppLanguage = AppLanguage.English) = ShopData(
        server = ShopServer(HttpClients.shop("https://shop.example.test", { language.tag }, engine)) { true },
        stores = ShopStores(copies = MemoryStore(), store = own, secrets = secrets),
        language = { language },
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        shared = { if (it == "shop.json") SAMPLES else NO_NAMES }
    )

    private suspend fun ShopData.set(vararg set: Scenario) {
        scenarios.clear()
        set.forEach { scenarios.set(it, isOn = true) }
    }

    private fun paths() = asked.map { it.path }

    @Test
    fun what_is_set_is_told_at_once_and_is_still_set_at_the_next_start() = runTest {
        val scenarios = shop().scenarios
        assertEquals(emptySet(), scenarios.scenarios.first { it != null })
        scenarios.set(Scenario.SlowAnswer, isOn = true)
        scenarios.set(Scenario.Crash, isOn = true)
        scenarios.set(Scenario.SlowAnswer, isOn = false)
        assertEquals(setOf(Scenario.Crash), scenarios.scenarios.value)
        val later = shop().scenarios
        assertEquals(setOf(Scenario.Crash), later.scenarios.first { it != null })
        later.clear()
        assertEquals(emptySet(), later.scenarios.value)
        assertEquals(emptySet(), shop().scenarios.scenarios.first { it != null })
    }

    @Test
    fun each_scenario_has_something_that_happens() {
        val nothingSet = object : ScenarioRepository {
            override val scenarios = MutableStateFlow<Set<Scenario>?>(emptySet())

            override suspend fun set(scenario: Scenario, isOn: Boolean) = Unit

            override suspend fun clear() = Unit
        }
        assertEquals(Scenario.entries, Staging(nothingSet, PlatformFaults()).all.map { it.scenario }.sorted())
    }

    @Test
    fun the_kitchen_alone_is_slow_and_the_server_is_what_holds_it() = runTest {
        val shop = shop()
        shop.set(Scenario.SlowAnswer)
        ProductCategory.entries.forEach { shop.products.products(it) }
        val slow = asked.filter { it.delay == "3000" }
        assertEquals(listOf("/products/category/kitchen-accessories"), slow.map { it.path })
        shop.set()
        shop.products.products(ProductCategory.Kitchen)
        assertNull(asked.last().delay)
    }

    @Test
    fun a_search_fails_with_the_servers_own_answer_in_each_language_and_goes_again_once_that_is_over() = runTest {
        val pan = assertNotNull(SearchWords.of("pan"))
        listOf(AppLanguage.English, AppLanguage.Turkish).forEach { language ->
            asked.clear()
            val shop = shop(language)
            shop.set(Scenario.ServerError)
            assertEquals(Outcome.Failed(ShopFailure.Server), shop.products.search(pan))
            assertEquals(listOf("/http/500"), paths())
            shop.set()
            shop.products.search(pan)
            assertEquals(1, paths().count { it == "/http/500" })
        }
    }

    @Test
    fun a_sign_in_holds_for_a_minute_and_so_does_the_one_that_is_under_way() = runTest {
        fun life(path: String) = Json.parseToJsonElement(asked.last { it.path == path }.body)
            .jsonObject.getValue("expiresInMins").jsonPrimitive.int
        val shop = shop()
        shop.session.renew()
        assertEquals(emptyList(), paths(), "a guest has no keys to renew")
        shop.session.signIn(shop.session.samples().first())
        assertEquals(60, life("/auth/login"))
        shop.set(Scenario.ExpiredSignIn)
        shop.session.renew()
        assertEquals(1, life("/auth/refresh"))
        shop.set()
        shop.session.renew()
        assertEquals(60, life("/auth/refresh"))
    }

    @Test
    fun every_card_is_turned_down_and_is_good_again_once_that_is_over() = runTest {
        val shop = shop()
        val ways = listOf(
            PaymentMethod.Saved(shop.payments.savedCards().first()),
            PaymentMethod.Card(TestCard.Ready)
        )
        shop.set(Scenario.DeclinedCard)
        ways.forEach { way ->
            assertEquals(Outcome.Failed(PaymentFailure.Declined), shop.payments.pay(Money(100), way))
        }
        assertTrue(shop.payments.savedCards().all { it.wasDeclined })
        assertEquals(setOf("/http/402"), paths().toSet())
        shop.set()
        ways.forEach { way -> assertEquals(Outcome.Success(Unit), shop.payments.pay(Money(100), way)) }
        assertFalse(shop.payments.savedCards().any { it.wasDeclined })
    }

    /** The acts themselves are not played: two of them close the app. */
    @Test
    fun a_fault_comes_at_its_own_mark_alone_and_only_while_it_is_set() {
        val set = MutableStateFlow<Set<Scenario>?>(null)
        val played = mutableListOf<Scenario>()
        val scenarios = object : ScenarioRepository {
            override val scenarios = set

            override suspend fun set(scenario: Scenario, isOn: Boolean) = Unit

            override suspend fun clear() = Unit
        }
        val staging = Staging(
            scenarios,
            listOf(
                BrokenOrder { played += Scenario.Crash },
                BrokenPhoto { played += Scenario.NativeCrash },
                HeldOrdering { played += Scenario.Freeze }
            )
        )
        val stage = LiveStage(staging)
        StageMark.entries.forEach(stage::reach)
        set.value = emptySet()
        StageMark.entries.forEach(stage::reach)
        assertEquals(emptyList(), played)
        val marks = mapOf(
            Scenario.Crash to StageMark.OrdersOpened,
            Scenario.NativeCrash to StageMark.PhotoOpened,
            Scenario.Freeze to StageMark.ListReordered
        )
        marks.forEach { (scenario, mark) ->
            played.clear()
            set.value = setOf(scenario)
            (StageMark.entries - mark).forEach(stage::reach)
            assertEquals(emptyList(), played)
            stage.reach(mark)
            assertEquals(listOf(scenario), played)
        }
    }

    @Test
    fun an_order_whose_date_is_broken_cannot_be_read() {
        assertTrue(runCatching { BrokenOrder.readBrokenDate() }.isFailure)
    }

    @Test
    fun the_server_that_was_written_is_kept_among_the_secrets_alone() = runTest {
        assertNull(shop().server.current())
        shop().server.set(MeasuringServer("https://pantrix.example", "px_sample01"))
        val kept = assertNotNull(shop().server.current())
        assertEquals(listOf("pantrix.example", "px_sample01"), listOf(kept.host, kept.key))
        assertEquals(setOf("server"), secrets.kept.keys)
        assertTrue(own.kept.values.none { "px_sample01" in it })
        shop().server.set(null)
        assertNull(shop().server.current())
    }
}

private const val NO_NAMES = """{"popular":[],"products":[],"reviewWords":{}}"""
