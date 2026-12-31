package com.pantrixapp.raf.feature.orders.pages.order

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.orders.pages.order.views.OrderScreen

/**
 * An order, on its view model.
 *
 * @param isBesideOrders Whether it stands beside the other orders, and not on a page of its own.
 * @param onBack Called to go back to them.
 */
@Composable
fun OrderPage(viewModel: OrderViewModel, isBesideOrders: Boolean = false, onBack: () -> Unit = {}) {
    MviScreen(viewModel, onEffect = { onBack() }) { state, onAction ->
        OrderScreen(state, onAction, isBesideOrders)
    }
}
