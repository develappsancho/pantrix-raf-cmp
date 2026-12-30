package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.NetworkAnswer
import com.pantrixapp.raf.core.network.NetworkFailure
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * The products from the server, with the device's copy behind them.
 *
 * The copy is shown where the server cannot be reached: no connection, no answer in time, too many requests, an outage.
 * Where the server does answer, and with a failure of its own, the failure is told: an older shelf would hide it.
 */
internal class LiveProductRepository(
    private val server: ShopServer,
    private val copies: DocumentStore,
    private val texts: Once<ProductTexts>,
    private val language: () -> AppLanguage
) : ProductRepository {
    /** Each product as it was last given, with the language it is written in. */
    private val given = MutableStateFlow(emptyMap<ProductId, Pair<AppLanguage, Product>>())

    /** The same of each product a shelf had. It says less of it than the product's own page. */
    private val onShelves = MutableStateFlow(emptyMap<ProductId, Pair<AppLanguage, Product>>())

    override suspend fun products(category: ProductCategory): Outcome<Fetched<List<Product>>, ShopFailure> =
        fetch("products-${category.key}", { products(category.key) }) { page: ProductPageAnswer, language ->
            page.products.mapNotNull { it.toProduct(texts.get(), language) }.also { products ->
                onShelves.update { known -> known + products.associate { it.id to (language to it) } }
            }
        }

    override suspend fun product(id: ProductId): Outcome<Fetched<Product>, ShopFailure> {
        // DummyJSON has products the shop does not sell.
        if (id !in withContext(Dispatchers.Default) { texts.get() }.ids) return Outcome.Failed(ShopFailure.NotFound)
        return fetch("product-${id.number}", { product(id.number) }) { answer: ProductAnswer, language ->
            answer.toProduct(texts.get(), language)?.also { product ->
                given.update { it + (id to (language to product)) }
            }
        }
    }

    override fun known(id: ProductId): Product? = given.value.spoken(id)

    override fun listed(id: ProductId): Product? = onShelves.value.spoken(id)

    /** A product that is written in the language the app speaks now. */
    private fun Map<ProductId, Pair<AppLanguage, Product>>.spoken(id: ProductId): Product? =
        this[id]?.takeIf { (written, _) -> written == language() }?.second

    /** Asks the server and keeps its answer, or gives the answer kept last where the server is away. */
    private suspend inline fun <reified Answer : Any, Value : Any> fetch(
        name: String,
        noinline request: suspend HttpClient.() -> Answer,
        crossinline read: suspend (Answer, AppLanguage) -> Value?
    ): Outcome<Fetched<Value>, ShopFailure> = withContext(Dispatchers.Default) {
        val language = language()
        val failure = when (val brought = server.ask(request)) {
            is NetworkAnswer.Failed -> brought.failure

            is NetworkAnswer.Success -> {
                val value = read(brought.answer, language)
                if (value != null) {
                    copies.write(name, brought.answer)
                    return@withContext Outcome.Success(Fetched(value))
                }
                NetworkFailure.Unreadable
            }
        }.toShopFailure()
        val kept = if (failure.isAway) copies.read<Answer>(name)?.let { read(it, language) } else null
        if (kept == null) Outcome.Failed(failure) else Outcome.Success(Fetched(kept, Origin.Device(failure)))
    }
}
