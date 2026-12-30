package com.pantrixapp.raf.feature.product.pages.product

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.product.pages.product.views.ProductScreen

/**
 * A product's page, on its view model.
 *
 * @param onOpen Called with where the page asks to go.
 */
@Composable
fun ProductPage(viewModel: ProductViewModel, onOpen: (ProductContract.Effect) -> Unit) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> ProductScreen(state, onAction) }
}
