package com.pantrixapp.raf.feature.catalog.pages.catalog

import com.pantrixapp.raf.core.analytics.AppEvent
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFilter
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
 * @param memory Keeps the order and the filter while the app is made anew.
 */
class CatalogViewModel(
    category: ProductCategory?,
    private val loadCatalog: LoadCatalog,
    private val addToCart: AddToCart,
    private val events: EventTracking,
    private val stage: Stage,
    private val memory: PageMemory
) : MviViewModel<State, Action, Effect>(memory.state(category)) {
    override fun onStart() = readProducts()

    override fun onReturn() {
        // Coming back to a list that is whole asks for nothing. An older one, or none, is tried again.
        val products = currentState.products
        if (products != LoadState.Loading && products.valueOrNull?.source != Origin.Server) refresh()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Refresh -> refresh()

            // Who draws the list down is not kept waiting for it to begin anew.
            Action.AskAgain -> if (!currentState.isRefreshing) readProducts(keepsLast = true, isQuiet = true)

            Action.OpenOrder -> setState { copy(sheet = Sheet.Order(order)) }

            Action.OpenFilter -> setState { copy(sheet = Sheet.Filter(filter)) }

            // A press that comes as the sheet closes opens it no more.
            is Action.Draft -> setState { copy(sheet = sheet?.let { action.sheet }) }

            Action.TakeDraft -> takeDraft()

            Action.CloseSheet -> setState { copy(sheet = null) }

            is Action.SetOrder -> setOrder(action.order)

            is Action.SetFilter -> setFilter(action.filter)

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

            is Sheet.Filter -> setFilter(sheet.draft)

            null -> Unit
        }
    }

    override fun onCleared() = memory.forget()

    private fun setFilter(filter: ProductFilter) {
        setState { copy(filter = filter, sheet = null) }
        memory.filter = filter
    }

    private fun setOrder(order: ProductOrder) {
        if (order == currentState.order) return
        setState { copy(order = order) }
        memory.order = order
        stage.reach(StageMark.ListReordered)
        // The server is asked anew: what it had in one order may have changed by the time of another.
        readProducts()
    }

    /** What was loaded before stays while the new answer is on its way, where there is any. */
    private fun refresh() = readProducts(keepsLast = currentState.products.valueOrNull != null)

    private fun readProducts(keepsLast: Boolean = false, isQuiet: Boolean = false) {
        val (category, _, order) = currentState
        setState { copy(isRefreshing = keepsLast && !isQuiet) }
        load(
            key = "products",
            into = {
                val isOlder = it.valueOrNull?.source is Origin.Device
                copy(
                    products = it,
                    isRefreshing = isRefreshing && it == LoadState.Loading,
                    missed = if (isOlder) missed + 1 else 0
                )
            },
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

/** The list as it was left, or as every list begins. */
private fun PageMemory.state(category: ProductCategory?) =
    State(category, order = order ?: ProductOrder.Popular, filter = filter)

private var PageMemory.order: ProductOrder?
    get() = this["order"]?.let { key -> ProductOrder.entries.firstOrNull { it.key == key } }
    set(order) = set("order", order?.key)

private var PageMemory.filter: ProductFilter
    get() = ProductFilter(
        most = this["most"]?.toIntOrNull()?.let(::Money),
        leastRating = this["least_rating"]?.toIntOrNull(),
        isInStockOnly = this["in_stock"] != null
    )
    set(filter) {
        this["most"] = filter.most?.cents?.toString()
        this["least_rating"] = filter.leastRating?.toString()
        this["in_stock"] = if (filter.isInStockOnly) "yes" else null
    }
