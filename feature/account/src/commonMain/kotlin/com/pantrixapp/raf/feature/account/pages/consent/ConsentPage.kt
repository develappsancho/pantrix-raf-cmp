package com.pantrixapp.raf.feature.account.pages.consent

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviEffects
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.account.pages.consent.views.ConsentScreen

/** The question whether the app may be measured, on its view model. [ConsentEffects] hears of the answer. */
@Composable
fun ConsentPage(viewModel: ConsentViewModel) {
    MviScreen(viewModel, onEffect = null) { state, onAction -> ConsentScreen(state, onAction) }
}

/** Hears that the person has answered. It stands over the page, which is gone by then. */
@Composable
fun ConsentEffects(viewModel: ConsentViewModel, onAnswered: () -> Unit) = MviEffects(viewModel) { onAnswered() }
