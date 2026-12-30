package com.pantrixapp.raf.di

import com.pantrixapp.raf.feature.cart.pages.cart.CartViewModel
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedViewModel
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import com.pantrixapp.raf.shell.AppViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.time.Clock

/** What stands behind each page. */
internal val pagesModule = module {
    viewModel { AppViewModel(get()) }
    viewModel { DiscoverViewModel(get(), get(), get()) }
    viewModel { (number: Int) -> ProductViewModel(number, get(), get(), get(), get()) }
    viewModel { (number: Int) -> ReviewsViewModel(number, get()) }
    viewModel { CartViewModel(get(), get(), get(), get()) }
    viewModel { CheckoutViewModel(get(), get(), get(), get(), get(), get(), get(), Clock.System) }
    viewModel { (number: String) -> OrderedViewModel(number, get(), get()) }
}
