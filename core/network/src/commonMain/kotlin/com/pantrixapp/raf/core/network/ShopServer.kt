package com.pantrixapp.raf.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException

/** Why a request brought no answer that could be used. */
sealed interface NetworkFailure {
    /** The device has no connection, and had none: nothing was sent. */
    data object Offline : NetworkFailure

    /** The connection went while the request was on its way. The server may have had it. */
    data object Dropped : NetworkFailure

    /** No answer came: in time, or at all. */
    data object Unreachable : NetworkFailure

    /** The server answered with a status that is not a success. */
    data class Status(val code: Int) : NetworkFailure

    /** The answer was not what the endpoint promises. */
    data object Unreadable : NetworkFailure
}

/** What a request brought: an answer, or why there is none. */
sealed interface NetworkAnswer<out Answer> {
    data class Success<out Answer>(val answer: Answer) : NetworkAnswer<Answer>

    data class Failed(val failure: NetworkFailure) : NetworkAnswer<Nothing>
}

/**
 * The shop's server.
 *
 * @param client What the requests go through: [HttpClients.shop].
 * @param connection Whether the device is connected, which tells a server that is away from a device that is.
 */
class ShopServer(private val client: HttpClient, private val connection: Connection) {
    /** The same server, with something on the way to it that may have it asked for something else. */
    fun through(detour: suspend (HttpRequestBuilder) -> Unit): ShopServer {
        val way = createClientPlugin("Detour") { onRequest { request, _ -> detour(request) } }
        return ShopServer(client.config { install(way) }, connection)
    }

    /**
     * Asks the server something, and says how it went. A request that is cancelled goes on as a cancellation.
     *
     * Whatever else is thrown is a server that was not reached: each engine has failures of its own, and a browser's is
     * an `Error` and no `Exception`.
     */
    @Suppress("TooGenericExceptionCaught")
    suspend fun <Answer> ask(request: suspend HttpClient.() -> Answer): NetworkAnswer<Answer> {
        // It is asked all the same: a server on this very computer needs no connection.
        val wasUp = connection.isUp()
        return try {
            NetworkAnswer.Success(client.request())
        } catch (failure: Throwable) {
            currentCoroutineContext().ensureActive()
            NetworkAnswer.Failed(whyOf(failure, wasUp))
        }
    }

    private fun whyOf(failure: Throwable, wasUp: Boolean): NetworkFailure = when (failure) {
        is ResponseException -> NetworkFailure.Status(failure.response.status.value)

        is SerializationException, is ContentConvertException, is NoTransformationFoundException ->
            NetworkFailure.Unreadable

        else -> when {
            connection.isUp() -> NetworkFailure.Unreachable
            wasUp -> NetworkFailure.Dropped
            else -> NetworkFailure.Offline
        }
    }
}
