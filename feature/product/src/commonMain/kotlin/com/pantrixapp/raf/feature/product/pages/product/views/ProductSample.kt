package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Added
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class ProductSample(val label: String, val state: State) {
    Loaded("Loaded", loaded(sampleLamp())),
    Loading("Loading", State(cartCount = 4)),
    SoldOut("Sold out", loaded(sampleLamp(stock = 0))),
    Awaited("Sold out, and asked for", loaded(sampleLamp(stock = 0)).copy(isAwaited = true)),
    Gone("Gone from the shelf", State(LoadState.Failed(ShopFailure.NotFound))),
    Failed("Failed", State(LoadState.Failed(ShopFailure.Server)))
}

private fun loaded(product: Product) = State(LoadState.Loaded(product), cartCount = 4)

/** What was put in the cart by the last press, and the same where the cart had all there are. */
internal val sampleAdded = Added(sampleLamp(), quantity = 1, cart = Cart().adding(sampleLamp(), 1).cart)
internal val sampleNoneAdded = sampleAdded.copy(quantity = 0, cart = Cart().adding(sampleLamp(), 9).cart)

internal class ProductSamples : PreviewParameterProvider<ProductSample> {
    override val values = ProductSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = ProductSample.entries[index].label
}
