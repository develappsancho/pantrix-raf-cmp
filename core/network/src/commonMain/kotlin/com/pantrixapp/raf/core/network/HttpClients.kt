package com.pantrixapp.raf.core.network

import com.pantrix.kmp.ktor.PantrixKtor
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** What the platform sends its requests with. */
internal expect val platformEngine: HttpClientEngineFactory<*>

/** The app's ways out. Each waits a quarter of a minute for an answer at the most. */
object HttpClients {
    private const val PATIENCE_MILLIS = 15_000L
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * The way to the shop's server. Pantrix hears of each request, once the person allowed it.
     *
     * @param address The address every endpoint stands under.
     * @param language Tells the language the products are asked for in, as `tr`. It is asked with each request.
     * @param engine What sends the requests: the platform's own, or a test's.
     */
    fun shop(address: String, language: () -> String, engine: HttpClientEngine? = null): HttpClient {
        val root = if (address.endsWith('/')) address else "$address/"
        val config: HttpClientConfig<*>.() -> Unit = {
            expectSuccess = true
            install(PantrixKtor)
            install(HttpTimeout) { requestTimeoutMillis = PATIENCE_MILLIS }
            install(ContentNegotiation) { json(json) }
            defaultRequest {
                url(root)
                headers.append(HttpHeaders.AcceptLanguage, language())
            }
        }
        return if (engine == null) HttpClient(platformEngine, config) else HttpClient(engine, config)
    }

    /** The way to the products' photos, which are at an address of their own. */
    fun photos(): HttpClient = HttpClient(platformEngine) {
        install(HttpTimeout) { requestTimeoutMillis = PATIENCE_MILLIS }
    }
}
