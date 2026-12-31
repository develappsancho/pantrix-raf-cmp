package com.pantrixapp.raf.feature.catalog.pages.catalog

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.core.designsystem.parts.AskAgain
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.CatalogScreen

/**
 * A list of products, on its view model.
 *
 * @param chosen The product that was looked at last. It stands beside the list where there is room for both, and the
 *   first one does where none was.
 * @param onOpen Called with where the page asks to go.
 * @param product Draws a product's page, for its place beside the list.
 */
@Composable
fun CatalogPage(
    viewModel: CatalogViewModel,
    chosen: ProductId?,
    onOpen: (CatalogContract.Effect) -> Unit,
    product: @Composable (ProductId) -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction ->
        AskAgain(state.missed) { onAction(CatalogContract.Action.AskAgain) }
        CatalogScreen(state, onAction, chosen, product)
    }
}
