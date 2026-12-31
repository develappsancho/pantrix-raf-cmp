package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.NetworkAnswer
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.Stage
import com.pantrixapp.raf.domain.StageMark
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * What only the platform can have go wrong, and what it does before the app closes by a fault.
 *
 * @property beforeClosing What is done first, for the app to open again where it begins.
 * @property touchForeignMemory Closes the app from C code. In a test nothing happens.
 */
class PlatformFaults(val beforeClosing: () -> Unit = {}, val touchForeignMemory: () -> Unit = {})

/** The scenarios, and which of them are set now. */
internal class Staging(private val scenarios: ScenarioRepository, val all: List<StagedScenario>) {
    constructor(scenarios: ScenarioRepository, faults: PlatformFaults) : this(
        scenarios,
        listOf(
            SlowKitchen,
            FailingSearch,
            ShortSignIn,
            DecliningBank,
            BrokenOrder {
                faults.beforeClosing()
                BrokenOrder.readBrokenDate()
            },
            BrokenPhoto {
                faults.beforeClosing()
                faults.touchForeignMemory()
            },
            HeldOrdering()
        )
    )

    /** What is set now. It is waited for in the moment until it is read as the app is opened. */
    private suspend fun current(): List<StagedScenario> {
        val set = scenarios.scenarios.filterNotNull().first()
        return all.filter { it.scenario in set }
    }

    /** The same at once, for a page that cannot wait: it is read before the first one is drawn. */
    fun known(): List<StagedScenario> {
        val set = scenarios.scenarios.value.orEmpty()
        return all.filter { it.scenario in set }
    }

    /** How long a sign-in holds, in minutes. */
    suspend fun signInLife(): Int = current().mapNotNull { it.signInLife }.minOrNull() ?: LIFE_MINUTES

    /**
     * Has happen on the way to the server what is set. The server itself is asked for it, so that what goes wrong is a
     * real request that went wrong.
     */
    suspend fun stage(request: HttpRequestBuilder) = current().forEach { it.stage(request) }

    suspend fun searchDetours(): List<Int> = current().mapNotNull { it.searchDetour }

    private companion object {
        const val LIFE_MINUTES = 60
    }
}

/**
 * The shop's products, whose search the stockroom may have fail: a search is another request in each language, and one
 * thing in the shop.
 */
internal class StagedProductRepository(
    private val products: ProductRepository,
    private val server: ShopServer,
    private val staging: Staging
) : ProductRepository by products {
    override suspend fun search(words: SearchWords): Outcome<Fetched<List<Product>>, ShopFailure> {
        staging.searchDetours().forEach { status ->
            // The address answers with the status it names. What it says is not looked at.
            val answer = server.ask { get("http/$status") }
            if (answer is NetworkAnswer.Failed) return Outcome.Failed(answer.failure.toShopFailure())
        }
        return products.search(words)
    }
}

/** Has the scenarios that are set happen where the shop comes to their mark. */
internal class LiveStage(private val staging: Staging) : Stage {
    override fun reach(mark: StageMark) = staging.known().forEach { it.reach(mark) }
}
