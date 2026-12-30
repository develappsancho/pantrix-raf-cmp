package com.pantrixapp.raf.feature.account.pages.account

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.account.pages.account.views.AccountScreen

/**
 * The account, on its view model.
 *
 * @param onOpen Called with where the page asks to go.
 * @param cards The saved cards, for their place beside the page where the window has room for both.
 */
@Composable
fun AccountPage(
    viewModel: AccountViewModel,
    onOpen: (AccountContract.Effect) -> Unit,
    cards: @Composable () -> Unit
) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> AccountScreen(state, onAction, cards) }
}
