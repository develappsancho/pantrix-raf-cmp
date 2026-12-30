package com.pantrixapp.raf.feature.product.pages.product

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.product.pages.product.views.ProductScreen

/**
 * A product's page, on its view model.
 *
 * @param isBesideList Whether it stands beside the list it was chosen from, and not on a page of its own.
 * @param onOpen Called with where the page asks to go.
 */
@Composable
fun ProductPage(
    viewModel: ProductViewModel,
    isBesideList: Boolean = false,
    onOpen: (ProductContract.Effect) -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> ProductScreen(state, onAction, isBesideList) }
}
