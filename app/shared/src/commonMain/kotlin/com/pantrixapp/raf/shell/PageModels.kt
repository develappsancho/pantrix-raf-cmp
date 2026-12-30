package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.cart.pages.cart.CartViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedViewModel
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** What stands behind each page, for as long as the page is open: the app's own, or a preview's. */
internal interface PageModels {
    @Composable
    fun discover(): DiscoverViewModel

    @Composable
    fun product(id: ProductId): ProductViewModel

    @Composable
    fun reviews(id: ProductId): ReviewsViewModel

    @Composable
    fun cart(): CartViewModel

    @Composable
    fun ordered(number: String): OrderedViewModel
}

internal object KoinModels : PageModels {
    @Composable
    override fun discover(): DiscoverViewModel = koinViewModel()

    @Composable
    override fun product(id: ProductId): ProductViewModel = koinViewModel { parametersOf(id.number) }

    @Composable
    override fun reviews(id: ProductId): ReviewsViewModel = koinViewModel { parametersOf(id.number) }

    @Composable
    override fun cart(): CartViewModel = koinViewModel()

    @Composable
    override fun ordered(number: String): OrderedViewModel = koinViewModel { parametersOf(number) }
}
