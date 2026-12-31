package com.pantrixapp.raf.core.network

import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ShopServerTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private var isConnected = true

    private fun server(answer: MockRequestHandler) =
        ShopServer(HttpClients.shop("https://shop.example.test/api", { "ar" }, MockEngine(answer))) { isConnected }

    private suspend fun ShopServer.ask(): NetworkAnswer<JsonObject> = ask { get("products/47").body<JsonObject>() }

    @Test
    fun an_answer_is_read_and_the_address_and_the_language_go_along() = runTest {
        val server = server { request ->
            assertEquals("https://shop.example.test/api/products/47", request.url.toString())
            assertEquals("ar", request.headers[HttpHeaders.AcceptLanguage])
            respond("""{"id":47}""", headers = json)
        }
        assertEquals("47", assertIs<NetworkAnswer.Success<JsonObject>>(server.ask()).answer["id"].toString())
    }

    @Test
    fun something_on_the_way_may_have_it_asked_for_something_else() = runTest {
        val asked = mutableListOf<String>()
        val server = server { request ->
            asked += request.url.toString()
            respond("{}", headers = json)
        }
        server.through { it.url.parameters.append("delay", "3000") }.ask()
        server.ask()
        val address = "https://shop.example.test/api/products/47"
        assertEquals(listOf("$address?delay=3000", address), asked)
    }

    @Test
    fun a_status_that_is_no_success_is_told_by_its_number() = runTest {
        listOf(HttpStatusCode.NotFound, HttpStatusCode.TooManyRequests, HttpStatusCode.BadGateway).forEach { status ->
            val expected = NetworkAnswer.Failed(NetworkFailure.Status(status.value))
            assertEquals(expected, server { respond("{}", status, json) }.ask())
        }
    }

    @Test
    fun an_answer_that_is_not_what_was_promised_is_unreadable() = runTest {
        val expected = NetworkAnswer.Failed(NetworkFailure.Unreadable)
        assertEquals(expected, server { respond("[1, 2", headers = json) }.ask())
        val page = headersOf(HttpHeaders.ContentType, "text/html")
        assertEquals(expected, server { respond("<html></html>", headers = page) }.ask())
    }

    @Test
    fun a_server_that_is_away_is_told_from_a_device_that_is() = runTest {
        val broken = server { throw IOException("The connection was refused") }
        assertEquals(NetworkAnswer.Failed(NetworkFailure.Unreachable), broken.ask())
        isConnected = false
        assertEquals(NetworkAnswer.Failed(NetworkFailure.Offline), broken.ask())
        isConnected = true
        val dropped = server {
            isConnected = false
            throw IOException("The connection was lost")
        }
        assertEquals(NetworkAnswer.Failed(NetworkFailure.Dropped), dropped.ask())
    }

    @Test
    @Suppress("TooGenericExceptionThrown")
    fun a_failure_that_is_no_exception_is_a_server_that_was_not_reached() = runTest {
        // What a browser's engine throws.
        val expected = NetworkAnswer.Failed(NetworkFailure.Unreachable)
        assertEquals(expected, server { throw Error("Fail to fetch") }.ask())
    }

    @Test
    fun a_request_no_one_waits_for_any_more_brings_no_failure() = runTest {
        var brought: NetworkAnswer<JsonObject>? = null
        val asking = launch { brought = server { awaitCancellation() }.ask() }
        testScheduler.runCurrent()
        asking.cancel()
        asking.join()
        assertNull(brought)
    }
}
