package com.pantrixapp.raf.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException

/** Why a request brought no answer that could be used. */
sealed interface NetworkFailure {
    /** The device has no connection. */
    data object Offline : NetworkFailure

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
    /**
     * Asks the server something, and says how it went. A request that is cancelled goes on as a cancellation.
     *
     * Whatever else is thrown is a server that was not reached: each engine has failures of its own, and a browser's is
     * an `Error` and no `Exception`.
     */
    @Suppress("TooGenericExceptionCaught")
    suspend fun <Answer> ask(request: suspend HttpClient.() -> Answer): NetworkAnswer<Answer> = try {
        NetworkAnswer.Success(client.request())
    } catch (failure: Throwable) {
        currentCoroutineContext().ensureActive()
        NetworkAnswer.Failed(whyOf(failure))
    }

    private fun whyOf(failure: Throwable): NetworkFailure = when (failure) {
        is ResponseException -> NetworkFailure.Status(failure.response.status.value)

        is SerializationException, is ContentConvertException, is NoTransformationFoundException ->
            NetworkFailure.Unreadable

        else -> if (connection.isUp()) NetworkFailure.Unreachable else NetworkFailure.Offline
    }
}
