package com.pantrixapp.raf.feature.checkout.pages.ordered

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.checkout.pages.ordered.views.OrderedScreen

/**
 * An order that has just been placed, on its view model.
 *
 * @param onFollow Called to see where the order is.
 * @param onShop Called to go on shopping.
 * @param onNotHere Called where this device has no such order.
 */
@Composable
fun OrderedPage(viewModel: OrderedViewModel, onFollow: () -> Unit, onShop: () -> Unit, onNotHere: () -> Unit) {
    MviScreen(viewModel, onEffect = { onNotHere() }) { state, _ -> OrderedScreen(state, onFollow, onShop) }
}
