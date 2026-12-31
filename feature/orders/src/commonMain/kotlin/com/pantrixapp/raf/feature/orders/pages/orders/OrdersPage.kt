package com.pantrixapp.raf.feature.orders.pages.orders

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.orders.pages.orders.views.OrdersScreen

/**
 * The orders, on their view model.
 *
 * @param chosen The number of the order that was looked at last. It stands beside the others where there is room for
 *   both, and the latest one does where none was.
 * @param onOpen Called with where the page asks to go.
 * @param order An order's page by its number, for its place beside the others.
 */
@Composable
fun OrdersPage(
    viewModel: OrdersViewModel,
    chosen: String?,
    onOpen: (OrdersContract.Effect) -> Unit,
    order: @Composable (id: String) -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> OrdersScreen(state, onAction, chosen, order) }
}
