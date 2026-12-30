package com.pantrixapp.raf.feature.checkout.pages.ordered

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.NoAction
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedContract.Effect
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedContract.State

/** An order that has just been placed. */
object OrderedContract {
    /** @property products What was bought. Without them the order is told all the same. */
    data class State(
        val order: Order? = null,
        val products: LoadState<List<Product>, ShopFailure> = LoadState.Loading
    ) : MviState

    sealed interface Effect : MviEffect {
        /** This device has no such order: a browser was given the address of someone else's. */
        data object NotHere : Effect
    }
}

/**
 * @param id The order's number.
 * @param loadOrder Gives it.
 * @param loadProducts Gives what was bought in it.
 */
class OrderedViewModel(
    private val id: String,
    private val loadOrder: LoadOrder,
    private val loadProducts: LoadOrderedProducts
) : MviViewModel<State, NoAction, Effect>(State()) {
    override fun onStart() {
        launchLatest("order") {
            val order = loadOrder(id) ?: return@launchLatest setEffect(Effect.NotHere)
            // The checkout was over a shelf of the same products: they are there at once.
            val listed = loadProducts.listed(order)
            setState { copy(order = order, products = listed?.let { LoadState.Loaded(it) } ?: products) }
            if (listed == null) load("products", { copy(products = it) }) { loadProducts(order) }
        }
    }

    override fun onHandleAction(action: NoAction) = Unit
}
