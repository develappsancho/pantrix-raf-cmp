package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.di.Copies
import com.pantrixapp.raf.di.Own
import com.pantrixapp.raf.di.measuringModule
import com.pantrixapp.raf.di.pagesModule
import com.pantrixapp.raf.di.shopModule
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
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
    }

    @Test
    fun everything_a_page_stands_on_is_there() {
        val device = module {
            single { Connection { true } }
            single<DocumentStore>(Copies) { NothingKept }
            single<DocumentStore>(Own) { NothingKept }
        }
        val koin = koinApplication { modules(device, shopModule, pagesModule, measuringModule) }.koin
        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<DiscoverViewModel>())
        assertNotNull(koin.get<ProductViewModel> { parametersOf(LAMP) })
        assertNotNull(koin.get<ReviewsViewModel> { parametersOf(LAMP) })
        koin.close()
    }
}
