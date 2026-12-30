package com.pantrixapp.raf.feature.signin.pages.signin

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.signin.pages.signin.views.SignInScreen

/**
 * The page to sign in on, on its view model.
 *
 * @param onOpen Called with where the page asks to go.
 */
@Composable
fun SignInPage(viewModel: SignInViewModel, onOpen: (SignInContract.Effect) -> Unit) {
    MviScreen(viewModel, onEffect = onOpen) { state, onAction -> SignInScreen(state, onAction) }
}
