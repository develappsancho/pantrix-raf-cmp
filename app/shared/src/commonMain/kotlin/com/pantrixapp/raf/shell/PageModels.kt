package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.account.pages.account.AccountViewModel
import com.pantrixapp.raf.feature.account.pages.cards.CardsViewModel
import com.pantrixapp.raf.feature.cart.pages.cart.CartViewModel
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedViewModel
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.orders.pages.order.OrderViewModel
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import com.pantrixapp.raf.feature.search.pages.search.SearchViewModel
import com.pantrixapp.raf.feature.signin.pages.signin.SignInViewModel
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** What stands behind each page, for as long as the page is open: the app's own, or a preview's. */
internal interface PageModels {
    @Composable
    fun discover(): DiscoverViewModel

    @Composable
    fun search(): SearchViewModel

    /** @param category The shelf, or null for all of them. */
    @Composable
    fun catalog(category: ProductCategory?): CatalogViewModel

    /** A list has one for each product that is looked at in it. */
    @Composable
    fun product(id: ProductId): ProductViewModel

    @Composable
    fun reviews(id: ProductId): ReviewsViewModel

    @Composable
    fun cart(): CartViewModel

    @Composable
    fun ordered(number: String): OrderedViewModel

    @Composable
    fun orders(): OrdersViewModel

    /** The orders have one for each that is looked at beside them. */
    @Composable
    fun order(number: String): OrderViewModel

    @Composable
    fun signIn(): SignInViewModel

    @Composable
    fun account(): AccountViewModel

    @Composable
    fun cards(): CardsViewModel

    /** It stands over the pages, and is kept while the app is open. */
    @Composable
    fun stockroom(): StockroomViewModel
}

internal object KoinModels : PageModels {
    @Composable
    override fun discover(): DiscoverViewModel = koinViewModel()

    @Composable
    override fun search(): SearchViewModel = koinViewModel()

    @Composable
    override fun catalog(category: ProductCategory?): CatalogViewModel = koinViewModel { parametersOf(category) }

    @Composable
    override fun product(id: ProductId): ProductViewModel =
        koinViewModel(key = "product ${id.number}") { parametersOf(id.number) }

    @Composable
    override fun reviews(id: ProductId): ReviewsViewModel = koinViewModel { parametersOf(id.number) }

    @Composable
    override fun cart(): CartViewModel = koinViewModel()

    @Composable
    override fun ordered(number: String): OrderedViewModel = koinViewModel { parametersOf(number) }

    @Composable
    override fun orders(): OrdersViewModel = koinViewModel()

    @Composable
    override fun order(number: String): OrderViewModel = koinViewModel(key = "order $number") { parametersOf(number) }

    @Composable
    override fun signIn(): SignInViewModel = koinViewModel()

    @Composable
    override fun account(): AccountViewModel = koinViewModel()

    @Composable
    override fun cards(): CardsViewModel = koinViewModel()

    @Composable
    override fun stockroom(): StockroomViewModel = koinViewModel()
}
