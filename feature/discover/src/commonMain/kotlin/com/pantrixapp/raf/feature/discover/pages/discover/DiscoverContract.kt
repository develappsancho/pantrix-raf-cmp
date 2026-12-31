package com.pantrixapp.raf.feature.discover.pages.discover

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WeeklyShelf

/** This week's shelf: the first page of the shop. */
object DiscoverContract {
    /**
     * @property isRefreshing Whether a shelf that is shown is asked for again.
     * @property missed How many times in a row the shelf was only the one the device kept.
     * @property showsCrash Whether the person is told that the app ended by itself the last time.
     */
    data class State(
        val shelf: LoadState<Fetched<WeeklyShelf>, ShopFailure> = LoadState.Loading,
        val isRefreshing: Boolean = false,
        val missed: Int = 0,
        val showsCrash: Boolean = false,
        val isGuest: Boolean = false
    ) : MviState {
        /** One thing at a time: what the person looks at now comes before what happened last time. */
        val notice: Notice?
            get() {
                val source = shelf.valueOrNull?.source
                return when {
                    source is Origin.Device -> Notice.Older(source.why)
                    showsCrash -> Notice.Crashed
                    else -> null
                }
            }
    }

    /** What is said over the shelf, in the search field's place. */
    sealed interface Notice {
        /** The shelf is the one kept on the device, and why. */
        data class Older(val why: ShopFailure) : Notice

        /** The app ended by itself the last time. */
        data object Crashed : Notice
    }

    sealed interface Action : MviAction {
        data object Refresh : Action

        /** Asks for the shelf again without a word: nobody has pressed anything. */
        data object AskAgain : Action

        data object CloseNotice : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data class Product(val id: ProductId) : Effect

        /** @property category The shelf, or null for all of them. */
        data class Catalog(val category: ProductCategory?) : Effect

        data object Search : Effect

        data object SignIn : Effect

        data object Stockroom : Effect
    }
}
