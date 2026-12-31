package com.pantrixapp.raf.di

import com.pantrixapp.raf.device.BUILT_VERSION
import com.pantrixapp.raf.domain.AppVersion
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.account.pages.account.AccountViewModel
import com.pantrixapp.raf.feature.account.pages.cards.CardsViewModel
import com.pantrixapp.raf.feature.cart.pages.cart.CartViewModel
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogViewModel
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedViewModel
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.orders.pages.order.OrderViewModel
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import com.pantrixapp.raf.feature.search.pages.search.SearchViewModel
import com.pantrixapp.raf.feature.signin.pages.signin.SignInViewModel
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomViewModel
import com.pantrixapp.raf.shell.AppViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.time.Clock

/** What stands behind each page. */
internal val pagesModule = module {
    viewModel { AppViewModel(get(), get(), get()) }
    viewModel { DiscoverViewModel(get(), get(), get()) }
    viewModel { SearchViewModel(get(), get(), get(), get()) }
    // No shelf is every shelf, and Koin does not hand a null out as the others are.
    viewModel { params -> CatalogViewModel(params.getOrNull<ProductCategory>(), get(), get(), get(), get()) }
    viewModel { (number: Int) -> ProductViewModel(number, get(), get(), get(), get(), get()) }
    viewModel { (number: Int) -> ReviewsViewModel(number, get()) }
    viewModel { CartViewModel(get(), get(), get(), get(), get()) }
    viewModel { CheckoutViewModel(get(), get(), get(), get(), get(), get(), get(), Clock.System) }
    viewModel { SignInViewModel(get(), get()) }
    viewModel { AccountViewModel(get(), get(), get(), get(), get(), get(), AppVersion(BUILT_VERSION)) }
    viewModel { CardsViewModel(get(), Clock.System) }
    viewModel { StockroomViewModel(get(), get(), get(), get(), get()) }
    viewModel { (number: String) -> OrderedViewModel(number, get(), get()) }
    viewModel { OrdersViewModel(get(), get(), Clock.System, get()) }
    viewModel { (number: String) -> OrderViewModel(number, get(), get(), Clock.System) }
}
