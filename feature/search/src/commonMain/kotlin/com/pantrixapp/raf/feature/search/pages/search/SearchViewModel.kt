package com.pantrixapp.raf.feature.search.pages.search

import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.HandledFailure
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.LoadCatalog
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
 */
class SearchViewModel(
    private val loadCatalog: LoadCatalog,
    private val searchProducts: SearchProducts,
    private val recents: RecentSearches,
    private val failures: FailureTracking
) : MviViewModel<State, Action, Effect>(State()) {
    override fun onStart() {
        readShelves()
        observe(recents.watch(), "recents") { searches -> setState { copy(recents = searches) } }
    }

    override fun onReturn() {
        if (currentState.shelves is LoadState.Failed) readShelves()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            // A field tells of its text also where nothing was typed in it.
            is Action.Type ->
                if (action.query != currentState.query) setState { copy(query = action.query, asked = null) }

            Action.Search -> search(currentState.query)

            is Action.SearchAgain -> search(action.query)

            Action.ClearRecents -> launchLatest("recents") { recents.clear() }

            is Action.Open -> setEffect(action.place)
        }
    }

    private fun readShelves() {
        load("shelves", into = { copy(shelves = it) }) { loadCatalog(category = null).map { it.value } }
    }

    private fun search(query: String) {
        val words = SearchWords.of(query) ?: return
        setState { copy(query = query, asked = words, isSlow = false) }
        load("found", into = { copy(found = it) }) {
            searchProducts(words).also {
                if (it == Outcome.Failed(ShopFailure.Server)) failures.track(HandledFailure.SearchFailed)
            }
        }
        launchLatest("patience") {
            delay(Patience)
            setState { copy(isSlow = found == LoadState.Loading) }
        }
        launchLatest("recents") { recents.add(words) }
    }

    private companion object {
        /** How long an answer may take before the person is told that it does. */
        val Patience = 2.seconds
    }
}
