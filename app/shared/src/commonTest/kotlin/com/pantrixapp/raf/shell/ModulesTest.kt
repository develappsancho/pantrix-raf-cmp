package com.pantrixapp.raf.shell

import androidx.lifecycle.SavedStateHandle
import com.pantrixapp.raf.core.analytics.Measuring
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.data.PlatformFaults
import com.pantrixapp.raf.device.LanguageKeeper
import com.pantrixapp.raf.device.PageMemories
import com.pantrixapp.raf.device.Presses
import com.pantrixapp.raf.device.WhatIsMeasured
import com.pantrixapp.raf.di.Copies
import com.pantrixapp.raf.di.Own
import com.pantrixapp.raf.di.Secrets
import com.pantrixapp.raf.di.measuringModule
import com.pantrixapp.raf.di.pagesModule
import com.pantrixapp.raf.di.shopModule
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.account.pages.account.AccountViewModel
import com.pantrixapp.raf.feature.account.pages.cards.CardsViewModel
import com.pantrixapp.raf.feature.account.pages.consent.ConsentViewModel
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
import kotlinx.serialization.KSerializer
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class ModulesTest {
    private object NothingKept : DocumentStore {
        override suspend fun <Value : Any> read(name: String, serializer: KSerializer<Value>): Value? = null

        override suspend fun <Value : Any> write(name: String, value: Value, serializer: KSerializer<Value>) = Unit

        override suspend fun remove(name: String) = Unit
    }

    private object English : LanguageKeeper {
        override val tag = "en"

        override fun keep(language: AppLanguage) = Unit
    }

    @Test
    fun everything_a_page_stands_on_is_there() {
        val device = module {
            single { Connection { true } }
            single<DocumentStore>(Copies) { NothingKept }
            single<DocumentStore>(Own) { NothingKept }
            single<DocumentStore>(Secrets) { NothingKept }
            single<LanguageKeeper> { English }
            single { PlatformFaults() }
            single { PageMemories { _, _ -> PageMemory.Short() } }
            factory { SavedStateHandle() }
        }
        val koin = koinApplication { modules(device, shopModule, pagesModule, measuringModule(target = null)) }.koin
        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<WhatIsMeasured>())
        assertNotNull(koin.get<Measuring>())
        assertNotNull(koin.get<Presses>())
        assertNotNull(koin.get<ConsentViewModel>())
        assertNotNull(koin.get<DiscoverViewModel>())
        assertNotNull(koin.get<SearchViewModel>())
        assertNotNull(koin.get<CatalogViewModel> { parametersOf(null) })
        assertNotNull(koin.get<CatalogViewModel> { parametersOf(ProductCategory.Home) })
        assertNotNull(koin.get<ProductViewModel> { parametersOf(LAMP) })
        assertNotNull(koin.get<ReviewsViewModel> { parametersOf(LAMP) })
        assertNotNull(koin.get<CartViewModel>())
        assertNotNull(koin.get<CheckoutViewModel>())
        assertNotNull(koin.get<OrderedViewModel> { parametersOf("RF-2612-01") })
        assertNotNull(koin.get<OrdersViewModel>())
        assertNotNull(koin.get<OrderViewModel> { parametersOf("RF-2612-01") })
        assertNotNull(koin.get<SignInViewModel>())
        assertNotNull(koin.get<AccountViewModel>())
        assertNotNull(koin.get<CardsViewModel>())
        assertNotNull(koin.get<StockroomViewModel>())
        koin.close()
    }
}
