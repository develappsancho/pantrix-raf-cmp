package com.pantrixapp.raf.feature.catalog.pages.catalog

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.Stage
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Added
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Effect
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * @param category The shelf, or null for all of them.
 * @param loadCatalog Gives its products.
 * @param addToCart Puts one of them in the cart.
 * @param events Hears that it was.
 * @param stage Is told that the list was put in another order.
 */
class CatalogViewModel(
    category: ProductCategory?,
    private val loadCatalog: LoadCatalog,
    private val addToCart: AddToCart,
    private val events: EventTracking,
    private val stage: Stage
) : MviViewModel<State, Action, Effect>(State(category)) {
    override fun onStart() = readProducts()

    override fun onReturn() {
        // Coming back to a list that is whole asks for nothing. An older one, or none, is tried again.
        val products = currentState.products
        if (products != LoadState.Loading && products.valueOrNull?.source != Origin.Server) refresh()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Refresh -> refresh()

            Action.OpenOrder -> setState { copy(sheet = Sheet.Order(order)) }

            Action.OpenFilter -> setState { copy(sheet = Sheet.Filter(filter)) }

            // A press that comes as the sheet closes opens it no more.
            is Action.Draft -> setState { copy(sheet = sheet?.let { action.sheet }) }

            Action.TakeDraft -> takeDraft()

            Action.CloseSheet -> setState { copy(sheet = null) }

            is Action.SetOrder -> setOrder(action.order)

            is Action.SetFilter -> setState { copy(filter = action.filter, sheet = null) }

            is Action.Add -> add(action.product)

            is Action.Open -> setEffect(action.place)
        }
    }

    private fun takeDraft() {
        when (val sheet = currentState.sheet) {
            is Sheet.Order -> {
                setState { copy(sheet = null) }
                setOrder(sheet.draft)
            }

            is Sheet.Filter -> setState { copy(filter = sheet.draft, sheet = null) }

            null -> Unit
        }
    }

    private fun setOrder(order: ProductOrder) {
        if (order == currentState.order) return
        setState { copy(order = order) }
        stage.reach(StageMark.ListReordered)
        // The server is asked anew: what it had in one order may have changed by the time of another.
        readProducts()
    }

    /** What was loaded before stays while the new answer is on its way, where there is any. */
    private fun refresh() = readProducts(keepsLast = currentState.products.valueOrNull != null)

    private fun readProducts(keepsLast: Boolean = false) {
        val (category, _, order) = currentState
        setState { copy(isRefreshing = keepsLast) }
        load(
            key = "products",
            into = { copy(products = it, isRefreshing = isRefreshing && it == LoadState.Loading) },
            showsLoading = !keepsLast
        ) { loadCatalog(category, order) }
    }

    private fun add(product: Product) {
        // While it says what the last press did there is nothing to press.
        if (currentState.added?.id == product.id) return
        launchLatest("add") {
            val quantity = addToCart(product, 1).answer
            if (quantity > 0) events.track(AppEvent.AddedToCart(product.id.number, quantity))
            setState { copy(added = Added(product.id, quantity)) }
            delay(Told)
            setState { copy(added = null) }
        }
    }

    private companion object {
        /** How long a product says that it was put in the cart. */
        val Told = 2.seconds
    }
}
