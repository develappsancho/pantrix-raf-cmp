package com.pantrixapp.raf.feature.account.pages.cards

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.account.pages.cards.views.CardsScreen

/**
 * The saved cards, on their view model.
 *
 * @param isBesideAccount Whether they stand beside the account, and not on a page of their own.
 * @param onBack Called to go back to the account.
 */
@Composable
fun CardsPage(viewModel: CardsViewModel, isBesideAccount: Boolean = false, onBack: () -> Unit = {}) {
    MviScreen(viewModel, onEffect = { onBack() }) { state, onAction ->
        CardsScreen(state, onAction, isBesideAccount)
    }
}
