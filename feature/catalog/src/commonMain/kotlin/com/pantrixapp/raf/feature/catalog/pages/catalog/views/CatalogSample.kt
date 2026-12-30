package com.pantrixapp.raf.feature.catalog.pages.catalog.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class CatalogSample(val label: String, val state: State) {
    Kitchen("The kitchen", kitchen),
    Loading("Loading", State(ProductCategory.Kitchen)),
    Filtered("Filtered", kitchen.copy(filter = filter)),
    None("No product fits", kitchen.copy(filter = ProductFilter(most = Money.ofDollars(6), leastRating = 5))),
    End("The end of a short shelf", loaded(ProductCategory.Home, sampleCatalog.take(1))),
    SoldOut(
        "One of them sold out",
        loaded(
            ProductCategory.Kitchen,
            sampleCatalog.drop(1).mapIndexed { i, product -> if (i == 1) product.copy(stock = 0) else product }
        )
    ),
    Older(
        "What the device kept",
        kitchen.copy(products = LoadState.Loaded(kitchenOf(Origin.Device(ShopFailure.Offline))))
    ),
    Failed("Failed", State(ProductCategory.Kitchen, LoadState.Failed(ShopFailure.Server))),
    Ordering("Choosing the order", kitchen.copy(sheet = Sheet.Order(ProductOrder.Popular))),
    Filtering("Choosing the filter", kitchen.copy(sheet = Sheet.Filter(filter)));

    /** Whether something is open over the list, in a window of its own. */
    val hasSheet: Boolean get() = state.sheet != null
}

private val filter get() = ProductFilter(most = Money.ofDollars(20), leastRating = 4, isInStockOnly = true)
private val kitchen get() = State(ProductCategory.Kitchen, LoadState.Loaded(kitchenOf(Origin.Server)))

private fun kitchenOf(source: Origin) =
    Fetched(sampleCatalog.filter { it.category == ProductCategory.Kitchen }, source)

private fun loaded(category: ProductCategory, products: List<Product>) =
    State(category, LoadState.Loaded(Fetched(products)))

/** All the shelves in one list, as a window with a product beside it is drawn. */
internal val sampleAll get() = State(category = null, LoadState.Loaded(Fetched(sampleCatalog)))

internal class CatalogSamples : PreviewParameterProvider<CatalogSample> {
    override val values = CatalogSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = CatalogSample.entries[index].label
}
