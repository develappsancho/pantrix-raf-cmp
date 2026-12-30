package com.pantrixapp.raf.feature.checkout.pages.checkout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pantrixapp.raf.core.common.mvi.MviEffects
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.CheckoutScreen

/**
 * The checkout, on its view model. Where it asks to go is heard by [CheckoutEffects].
 *
 * @param viewModel What stands behind the page. Whoever shows the page keeps it, so that what was written is still
 *   there as a folding phone is opened and the checkout moves beside the cart.
 * @param isBesideCart Whether it stands beside the cart, and not on a page of its own.
 */
@Composable
fun CheckoutPage(viewModel: CheckoutViewModel, isBesideCart: Boolean = false) {
    MviScreen(viewModel, onEffect = null) { state, onAction -> CheckoutScreen(state, onAction, isBesideCart) }
    LaunchedEffect(viewModel, isBesideCart) { if (!isBesideCart) viewModel.onAction(Action.Begin) }
}

/**
 * Hears where the checkout asks to go, also while another page is looked at: the bank may take its time, and the order
 * it brings is shown all the same.
 */
@Composable
fun CheckoutEffects(viewModel: CheckoutViewModel, onOpen: (CheckoutContract.Effect) -> Unit) =
    MviEffects(viewModel, onOpen)
