package com.pantrixapp.raf.feature.catalog.pages.catalog

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.priceSteps

/** One shelf of the shop, or all of them: ordered, and filtered. */
object CatalogContract {
    /**
     * @property category The shelf, or null for all of them.
     * @property isRefreshing Whether the products are asked for again while the ones before are still shown.
     * @property missed How many times in a row the products were only those the device kept.
     * @property added What was put in the cart a moment ago.
     */
    data class State(
        val category: ProductCategory?,
        val products: LoadState<Fetched<List<Product>>, ShopFailure> = LoadState.Loading,
        val order: ProductOrder = ProductOrder.Popular,
        val filter: ProductFilter = ProductFilter(),
        val sheet: Sheet? = null,
        val isRefreshing: Boolean = false,
        val missed: Int = 0,
        val added: Added? = null
    ) : MviState {
        private val all: List<Product>? = products.valueOrNull?.value

        /** The products the filter lets through, or null while there are none to filter. */
        val shown: List<Product>? = all?.filter(filter::lets)

        /** How many products the filter in the sheet would let through. */
        val draftCount: Int = (sheet as? Sheet.Filter)?.let { all?.count(it.draft::lets) } ?: 0

        /** The prices that can be asked for as the highest, whatever the filter is now. */
        val priceSteps: IntRange? = all?.priceSteps

        /** Why the products are those the device kept, where they are. */
        val older: ShopFailure? = (products.valueOrNull?.source as? Origin.Device)?.why
    }

    /** What is open over the list, with what was chosen in it so far. The list changes as it is taken. */
    sealed interface Sheet {
        data class Order(val draft: ProductOrder) : Sheet

        data class Filter(val draft: ProductFilter) : Sheet
    }

    /** @property quantity How many went into the cart: none where it has all of them. */
    data class Added(val id: ProductId, val quantity: Int)

    sealed interface Action : MviAction {
        /** Asks for the products again: the ones before stay until the new ones are there. */
        data object Refresh : Action

        /** Asks for the products again without a word: nobody has pressed anything. */
        data object AskAgain : Action

        data object OpenOrder : Action

        data object OpenFilter : Action

        /** Something was chosen in the open sheet. */
        data class Draft(val sheet: Sheet) : Action

        data object TakeDraft : Action

        data object CloseSheet : Action

        data class SetOrder(val order: ProductOrder) : Action

        data class SetFilter(val filter: ProductFilter) : Action

        /** Puts one of a product in the cart, with a mouse on it. */
        data class Add(val product: Product) : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Back : Effect

        data class Product(val id: ProductId) : Effect

        data object Search : Effect

        data object Stockroom : Effect
    }
}
