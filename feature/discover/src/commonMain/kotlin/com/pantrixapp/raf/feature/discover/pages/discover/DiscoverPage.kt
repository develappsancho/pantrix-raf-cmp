package com.pantrixapp.raf.feature.discover.pages.discover

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.core.designsystem.parts.AskAgain
import com.pantrixapp.raf.feature.discover.pages.discover.views.DiscoverScreen

/**
 * The first page of the shop, on its view model.
 *
 * @param onOpen Called with where the page asks to go.
 */
@Composable
fun DiscoverPage(viewModel: DiscoverViewModel, onOpen: (DiscoverContract.Effect) -> Unit) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction ->
        AskAgain(state.missed) { onAction(DiscoverContract.Action.AskAgain) }
        DiscoverScreen(state, onAction)
    }
}
