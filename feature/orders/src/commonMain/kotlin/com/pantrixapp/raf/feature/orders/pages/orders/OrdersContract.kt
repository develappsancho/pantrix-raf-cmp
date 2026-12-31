package com.pantrixapp.raf.feature.orders.pages.orders

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.isDeliveredAt
import kotlin.time.Instant

/** What the customer has bought. */
object OrdersContract {
    /**
     * @property now The time the orders are looked at, by which each has come as far as it has.
     * @property orders The orders, the latest first. Null until the device's are read.
     * @property products The products of the shop, which the orders are drawn with.
     */
    data class State(
        val now: Instant,
        val orders: List<Order>? = null,
        val products: LoadState<Map<ProductId, Product>, ShopFailure> = LoadState.Loading,
        val filter: Filter = Filter.All
    ) : MviState {
        /** The orders the filter lets through, or null while they are read. */
        val shown: List<Order>? = orders?.filter { order ->
            when (filter) {
                Filter.All -> true
                Filter.OnTheWay -> !order.isDeliveredAt(now)
                Filter.Delivered -> order.isDeliveredAt(now)
            }
        }
    }

    /** @property key The name a test finds it by. */
    enum class Filter(val key: String) {
        All("all"),
        OnTheWay("on_the_way"),
        Delivered("delivered")
    }

    sealed interface Action : MviAction {
        data object Retry : Action

        data class SetFilter(val filter: Filter) : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        /** @property id The order's number. */
        data class One(val id: String) : Effect

        data object Shop : Effect

        data object Stockroom : Effect
    }
}
