package com.pantrixapp.raf.feature.orders.pages.orders

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Stage
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.WatchOrders
import com.pantrixapp.raf.domain.map
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Action
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Effect
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.State
import kotlin.time.Clock

/**
 * @param watchOrders Tells what the customer has bought.
 * @param loadCatalog Gives the products of the shop.
 * @param clock Tells the time the orders are looked at.
 * @param stage Is told that the orders were opened.
 */
class OrdersViewModel(
    private val watchOrders: WatchOrders,
    private val loadCatalog: LoadCatalog,
    private val clock: Clock,
    private val stage: Stage
) : MviViewModel<State, Action, Effect>(State(now = clock.now())) {
    override fun onStart() {
        // An order placed while the page was away would else be one of the future.
        observe(watchOrders(), "orders") { orders -> setState { copy(orders = orders, now = clock.now()) } }
        readProducts()
        stage.reach(StageMark.OrdersOpened)
    }

    /** An order goes its way while the person is elsewhere. */
    override fun onReturn() {
        setState { copy(now = clock.now()) }
        if (currentState.products is LoadState.Failed) readProducts()
        stage.reach(StageMark.OrdersOpened)
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Retry -> readProducts()
            is Action.SetFilter -> setState { copy(filter = action.filter) }
            is Action.Open -> setEffect(action.place)
        }
    }

    private fun readProducts() {
        load("products", { copy(products = it) }) {
            loadCatalog(category = null).map { all -> all.value.associateBy { it.id } }
        }
    }
}
