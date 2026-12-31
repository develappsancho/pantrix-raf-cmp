package com.pantrixapp.raf.feature.search.pages.search

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.suggestedFor

/** Looking for a product. */
object SearchContract {
    /**
     * @property query What stands in the field.
     * @property recents What was looked for on the device, the last first.
     * @property shelves Every product of the shop: what is offered as one types, and what the shelves are drawn with.
     * @property asked What is looked for, or null while the person has not asked for it yet.
     * @property missed How many times in a row the server did not answer, and the device's own shelves were looked in.
     * @property isSlow Whether the answer takes so long that the person is told.
     */
    data class State(
        val query: String = "",
        val recents: List<String> = emptyList(),
        val shelves: LoadState<List<Product>, ShopFailure> = LoadState.Loading,
        val asked: SearchWords? = null,
        val found: LoadState<Fetched<List<Product>>, ShopFailure> = LoadState.Loading,
        val missed: Int = 0,
        val isSlow: Boolean = false
    ) : MviState {
        val phase: Phase = when (val words = asked ?: SearchWords.of(query)) {
            null -> Phase.Idle

            asked -> Phase.Answered(words)

            // The keyboard leaves no room for more.
            else -> Phase.Typing(words, shelves.valueOrNull.orEmpty().suggestedFor(words).take(MOST_OFFERED))
        }
    }

    sealed interface Phase {
        /** Nothing is typed. */
        data object Idle : Phase

        /** Something is typed and not asked for yet, with the products it may mean. */
        data class Typing(val words: SearchWords, val products: List<Product>) : Phase

        /** Something was asked for. What came of it is in `found`. */
        data class Answered(val words: SearchWords) : Phase
    }

    sealed interface Action : MviAction {
        data class Type(val query: String) : Action

        /** Asks for what stands in the field. */
        data object Search : Action

        data class SearchAgain(val query: String) : Action

        /** Asks the server for the same again without a word: nobody has pressed anything. */
        data object AskAgain : Action

        data object ClearRecents : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Back : Effect

        data class Product(val id: ProductId) : Effect

        /** @property category The shelf, or null for all of them. */
        data class Catalog(val category: ProductCategory?) : Effect
    }

    private const val MOST_OFFERED = 5
}
