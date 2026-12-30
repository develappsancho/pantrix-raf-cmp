package com.pantrixapp.raf.feature.discover.pages.discover.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WeeklyShelf
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class DiscoverSample(val label: String, val state: State) {
    Filled("Filled", filled()),
    Loading("Loading", State()),
    Failed("Failed", State(LoadState.Failed(ShopFailure.Server))),
    Guest("A guest", filled().copy(isGuest = true)),
    Offline("Offline", filled(Origin.Device(ShopFailure.Offline))),
    Busy("The server is busy", filled(Origin.Device(ShopFailure.Unavailable))),
    Crashed("After a crash", filled().copy(showsCrash = true))
}

private fun filled(source: Origin = Origin.Server): State {
    val counts = mapOf(ProductCategory.Kitchen to 30, ProductCategory.Home to 5)
    return State(LoadState.Loaded(Fetched(WeeklyShelf(sampleShelf, counts), source)))
}

internal class DiscoverSamples : PreviewParameterProvider<DiscoverSample> {
    override val values = DiscoverSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = DiscoverSample.entries[index].label
}
