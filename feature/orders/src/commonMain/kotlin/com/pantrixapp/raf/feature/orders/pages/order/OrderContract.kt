package com.pantrixapp.raf.feature.orders.pages.order

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import kotlin.time.Instant

/** One order, and how far it has come. */
object OrderContract {
    /**
     * @property now The time it is looked at.
     * @property order Null for a moment, until it is read from the device.
     * @property products What was bought, as the shop has it now. A product that has left the shelf is not among them.
     */
    data class State(
        val now: Instant,
        val order: Order? = null,
        val products: LoadState<Map<ProductId, Product>, ShopFailure> = LoadState.Loading
    ) : MviState

    sealed interface Action : MviAction {
        data object Retry : Action

        data object Back : Action
    }

    sealed interface Effect : MviEffect {
        /** The person goes back, or there is no such order here: a browser was given the address of someone else's. */
        data object Back : Effect
    }
}
