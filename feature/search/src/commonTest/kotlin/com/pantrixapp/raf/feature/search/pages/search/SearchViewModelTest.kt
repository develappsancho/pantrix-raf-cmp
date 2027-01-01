package com.pantrixapp.raf.feature.search.pages.search

import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.HandledFailure
import com.pantrixapp.raf.core.analytics.SearchFailedException
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.RecentSearches
import com.pantrixapp.raf.domain.SearchProducts
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.domain.sampleProduct
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Action
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Phase
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val failures = mutableListOf<HandledFailure>()
    private val products = mock<ProductRepository> {
        ProductCategory.entries.forEach { category ->
            everySuspend { products(category, any()) } returns
                Outcome.Success(Fetched(sampleCatalog.filter { it.category == category }))
        }
    }
    private val recents = object : RecentSearchRepository {
        override val searches = MutableStateFlow(listOf("wok", "pan"))

        override suspend fun add(words: SearchWords) =
            searches.update { before -> listOf(words.text) + before.filter { SearchWords.of(it) != words } }

        override suspend fun clear() = searches.update { emptyList() }
    }

    private fun answer(outcome: Outcome<Fetched<List<Product>>, ShopFailure>) {
        everySuspend { products.search(any()) } returns outcome
    }

    private val memory = PageMemory.Short()

    private fun opened() = SearchViewModel(
        LoadCatalog(products),
        SearchProducts(products),
        RecentSearches(recents),
        object : FailureTracking {
            override fun track(failure: HandledFailure) {
                failures += failure
            }
        },
        memory
    ).apply { appear() }

    private fun SearchViewModel.now() = state.value

    private fun SearchViewModel.offered() = assertIs<Phase.Typing>(now().phase).products.map { it.name }

    @Test
    fun `products are offered while one types and nothing is asked for`() = runViewModelTest {
        val viewModel = opened()
        assertEquals(Phase.Idle, viewModel.now().phase)
        viewModel.onAction(Action.Type("pa"))
        assertEquals(listOf("Pan"), viewModel.offered())
        viewModel.onAction(Action.Type("  "))
        assertEquals(Phase.Idle, viewModel.now().phase)
        assertEquals(listOf("wok", "pan"), viewModel.now().recents)
        verifySuspend(exactly(0)) { products.search(any()) }
    }

    @Test
    fun `what is asked for is answered and kept and typing goes on where the answer stood`() = runViewModelTest {
        val found = listOf(sampleProduct(68, "Pan"))
        answer(Outcome.Success(Fetched(found)))
        val viewModel = opened()
        viewModel.onAction(Action.Type("mug"))
        viewModel.onAction(Action.Search)
        assertEquals("mug", assertIs<Phase.Answered>(viewModel.now().phase).words.text)
        assertEquals(found, viewModel.now().found.valueOrNull?.value)
        assertEquals(listOf("mug", "wok", "pan"), viewModel.now().recents)
        // A field tells of its text also where nothing was typed in it.
        viewModel.onAction(Action.Type("mug"))
        assertIs<Phase.Answered>(viewModel.now().phase)
        viewModel.onAction(Action.Type("pa"))
        assertEquals(listOf("Pan"), viewModel.offered())
    }

    @Test
    fun `signs alone are not asked for`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.Type("?!"))
        viewModel.onAction(Action.Search)
        assertEquals(Phase.Idle, viewModel.now().phase)
        verifySuspend(exactly(0)) { products.search(any()) }
    }

    @Test
    fun `an earlier search is one press away and all of them go at once`() = runViewModelTest {
        answer(Outcome.Success(Fetched(emptyList())))
        val viewModel = opened()
        viewModel.onAction(Action.SearchAgain("pan"))
        assertEquals("pan", viewModel.now().query)
        assertEquals(listOf("pan", "wok"), viewModel.now().recents)
        viewModel.onAction(Action.ClearRecents)
        assertTrue(viewModel.now().recents.isEmpty())
    }

    @Test
    fun `a search the server failed at is told each time and one without a connection is not`() = runViewModelTest {
        answer(Outcome.Failed(ShopFailure.Offline))
        val viewModel = opened()
        viewModel.onAction(Action.SearchAgain("pan"))
        assertEquals(LoadState.Failed(ShopFailure.Offline), viewModel.now().found)
        assertTrue(failures.isEmpty())
        answer(Outcome.Failed(ShopFailure.Server))
        repeat(2) { viewModel.onAction(Action.Search) }
        assertEquals(2, failures.filterIsInstance<SearchFailedException>().size)
        assertEquals("pan", viewModel.now().query, "its words are kept, to be tried again")
        answer(Outcome.Success(Fetched(emptyList())))
        viewModel.onAction(Action.Search)
        assertEquals(LoadState.Loaded(Fetched(emptyList())), viewModel.now().found)
    }

    @Test
    fun `the person is told where it takes long and no more once it is there`() = runViewModelTest {
        val server = CompletableDeferred<Unit>()
        everySuspend { products.search(any()) } calls {
            server.await()
            Outcome.Success(Fetched(emptyList()))
        }
        val viewModel = opened()
        viewModel.onAction(Action.SearchAgain("pan"))
        advanceTimeBy(1.seconds)
        assertFalse(viewModel.now().isSlow)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertTrue(viewModel.now().isSlow)
        server.complete(Unit)
        viewModel.onAction(Action.SearchAgain("wok"))
        assertFalse(viewModel.now().isSlow)
        advanceTimeBy(3.seconds)
        assertFalse(viewModel.now().isSlow)
    }

    @Test
    fun `shelves that could not be had are tried again as the person comes back`() = runViewModelTest {
        everySuspend { products.products(any(), any()) } returns Outcome.Failed(ShopFailure.Offline)
        val viewModel = opened()
        assertIs<LoadState.Failed<ShopFailure>>(viewModel.now().shelves)
        everySuspend { products.products(any(), any()) } returns Outcome.Success(Fetched(sampleCatalog.take(1)))
        viewModel.appear()
        assertIs<LoadState.Loaded<List<Product>>>(viewModel.now().shelves)
    }

    @Test
    fun `what was found on the device is asked of the server again without a word`() = runViewModelTest {
        answer(Outcome.Success(Fetched(sampleShelf, Origin.Device(ShopFailure.Offline))))
        val viewModel = opened()
        viewModel.onAction(Action.SearchAgain("pan"))
        assertEquals(1, viewModel.state.value.missed)
        val recording = viewModel.record(this)
        answer(Outcome.Success(Fetched(sampleShelf)))
        viewModel.onAction(Action.AskAgain)
        assertEquals(Origin.Server, viewModel.state.value.found.valueOrNull?.source)
        assertEquals(0, viewModel.state.value.missed)
        assertTrue(recording.states.none { it.found == LoadState.Loading || it.isSlow })
        // Something else is being typed: the answer before is of no use.
        answer(Outcome.Failed(ShopFailure.Offline))
        viewModel.onAction(Action.Type("pans"))
        viewModel.onAction(Action.AskAgain)
        assertEquals(sampleShelf, viewModel.state.value.found.valueOrNull?.value)
    }

    @Test
    fun `a search is there again as the app is made anew and is counted once`() = runViewModelTest {
        answer(Outcome.Success(Fetched(sampleShelf)))
        opened().onAction(Action.SearchAgain("table lamp"))
        recents.searches.value = listOf("pan", "table lamp")
        val again = opened().state.value
        assertEquals("table lamp", again.query)
        assertEquals(SearchWords.of("table lamp"), again.asked)
        assertEquals(sampleShelf, again.found.valueOrNull?.value)
        assertEquals(listOf("pan", "table lamp"), recents.searches.value, "nobody has looked for it a second time")
        opened().onAction(Action.Type("pa"))
        assertEquals("pa" to null, opened().state.value.let { it.query to it.asked }, "it was not asked for yet")
        memory.forget()
        assertEquals("", opened().state.value.query, "another page")
    }
}
