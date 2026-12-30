package com.pantrixapp.raf.feature.product.pages.reviews.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class ReviewsSample(val label: String, val state: State) {
    Loaded("Loaded", State(LoadState.Loaded(sampleLamp()))),
    Loading("Loading", State()),
    Failed("Failed", State(LoadState.Failed(ShopFailure.Server)))
}

internal class ReviewsSamples : PreviewParameterProvider<ReviewsSample> {
    override val values = ReviewsSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = ReviewsSample.entries[index].label
}
