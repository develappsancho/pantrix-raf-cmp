package com.pantrixapp.raf.feature.orders.pages.order

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.map
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Action
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Effect
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.State
import kotlin.time.Clock

/**
 * @param id The order's number.
 * @param loadOrder Gives it.
 * @param loadProducts Gives what was bought in it.
 * @param clock Tells the time it is looked at.
 */
class OrderViewModel(
    private val id: String,
    private val loadOrder: LoadOrder,
    private val loadProducts: LoadOrderedProducts,
    private val clock: Clock
) : MviViewModel<State, Action, Effect>(State(now = clock.now())) {
    override fun onStart() {
        launchLatest("order") {
            val order = loadOrder(id) ?: return@launchLatest setEffect(Effect.Back)
            // Where the orders were over a shelf of the same products, they are there at once.
            val listed = loadProducts.listed(order)?.associateBy { it.id }
            setState { copy(order = order, products = listed?.let { LoadState.Loaded(it) } ?: products) }
            if (listed == null) readProducts(order)
        }
    }

    /** The order goes its way while the person is elsewhere. */
    override fun onReturn() {
        setState { copy(now = clock.now()) }
        if (currentState.products is LoadState.Failed) retry()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Retry -> retry()
            Action.Back -> setEffect(Effect.Back)
        }
    }

    private fun retry() {
        currentState.order?.let(::readProducts)
    }

    private fun readProducts(order: Order) {
        load("products", { copy(products = it) }) {
            loadProducts(order).map { found -> found.associateBy { it.id } }
        }
    }
}
