package com.pantrixapp.raf.feature.product.pages.reviews

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.core.common.mvi.MviScreen
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsScreen

/** What was written about a product, and its measures, on its view model. */
@Composable
fun ReviewsPage(viewModel: ReviewsViewModel, onBack: () -> Unit) {
    MviScreen(viewModel) { state, onAction -> ReviewsScreen(state, onAction, onBack) }
}
