package com.pantrixapp.raf.feature.cart.pages.cart

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.cart.pages.cart.views.CartScreen

/**
 * The cart, on its view model.
 *
 * @param onOpen Called with where the page asks to go.
 * @param checkout The checkout, which stands beside the cart where the window has room for both.
 */
@Composable
fun CartPage(
    viewModel: CartViewModel,
    onOpen: (CartContract.Effect) -> Unit,
    checkout: @Composable () -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> CartScreen(state, onAction, checkout) }
}
