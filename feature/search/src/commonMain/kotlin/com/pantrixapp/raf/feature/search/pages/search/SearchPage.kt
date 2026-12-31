package com.pantrixapp.raf.feature.search.pages.search

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.core.designsystem.parts.AskAgain
import com.pantrixapp.raf.feature.search.pages.search.views.SearchScreen

/**
 * Looking for a product, on its view model.
 *
 * @param isAskedToType Whether someone came here to type: the field takes the keyboard.
 * @param onAnswered Called as the field has it.
 * @param onOpen Called with where the page asks to go.
 */
@Composable
fun SearchPage(
    viewModel: SearchViewModel,
    isAskedToType: Boolean,
    onAnswered: () -> Unit,
    onOpen: (SearchContract.Effect) -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction ->
        AskAgain(state.missed) { onAction(SearchContract.Action.AskAgain) }
        SearchScreen(state, onAction, isAskedToType, onAnswered)
    }
}
