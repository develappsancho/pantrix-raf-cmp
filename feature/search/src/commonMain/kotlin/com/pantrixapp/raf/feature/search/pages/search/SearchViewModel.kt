package com.pantrixapp.raf.feature.search.pages.search

import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.SearchFailedException
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.RecentSearches
import com.pantrixapp.raf.domain.SearchProducts
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.map
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Action
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Effect
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.State
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * @param loadCatalog Gives every product of the shop.
 * @param searchProducts Looks for some.
 * @param recents Keeps what was looked for.
 * @param failures Hears of a search the server failed at.
 * @param memory Keeps what stands in the field, and what was asked for, while the app is made anew.
 */
class SearchViewModel(
    private val loadCatalog: LoadCatalog,
    private val searchProducts: SearchProducts,
    private val recents: RecentSearches,
    private val failures: FailureTracking,
    private val memory: PageMemory
) : MviViewModel<State, Action, Effect>(State(query = memory[TYPED].orEmpty())) {
    override fun onStart() {
        readShelves()
        observe(recents.watch(), "recents") { searches -> setState { copy(recents = searches) } }
        // The app was made anew while the answer was looked at.
        memory[ASKED]?.let(SearchWords::of)?.let(::ask)
    }

    override fun onReturn() {
        if (currentState.shelves is LoadState.Failed) readShelves()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            // A field tells of its text also where nothing was typed in it.
            is Action.Type -> if (action.query != currentState.query) type(action.query)

            Action.Search -> search(currentState.query)

            is Action.SearchAgain -> search(action.query)

            Action.AskAgain -> currentState.asked?.let { if (currentState.missed > 0) load(it, isQuiet = true) }

            Action.ClearRecents -> launchLatest("recents") { recents.clear() }

            is Action.Open -> setEffect(action.place)
        }
    }

    private fun readShelves() {
        load("shelves", into = { copy(shelves = it) }) { loadCatalog(category = null).map { it.value } }
    }

    override fun onCleared() = memory.forget()

    private fun type(query: String) {
        setState { copy(query = query, asked = null) }
        memory[TYPED] = query
        memory[ASKED] = null
    }

    private fun search(query: String) {
        val words = SearchWords.of(query) ?: return
        type(query)
        ask(words)
        launchLatest("recents") { recents.add(words) }
    }

    private fun ask(words: SearchWords) {
        memory[ASKED] = words.text
        setState { copy(asked = words, isSlow = false) }
        load(words)
        launchLatest("patience") {
            delay(Patience)
            setState { copy(isSlow = found == LoadState.Loading) }
        }
    }

    private fun load(words: SearchWords, isQuiet: Boolean = false) {
        load(
            key = "found",
            into = {
                val isOlder = it.valueOrNull?.source is Origin.Device
                copy(found = it, missed = if (isOlder) missed + 1 else 0)
            },
            showsLoading = !isQuiet
        ) {
            searchProducts(words).also {
                if (it == Outcome.Failed(ShopFailure.Server)) failures.track(SearchFailedException())
            }
        }
    }

    private companion object {
        /** How long an answer may take before the person is told that it does. */
        val Patience = 2.seconds

        const val TYPED = "typed"
        const val ASKED = "asked"
    }
}
