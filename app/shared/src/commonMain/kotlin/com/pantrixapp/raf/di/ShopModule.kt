package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.data.ShopData
import com.pantrixapp.raf.data.ShopStores
import com.pantrixapp.raf.device.DeviceLanguages
import com.pantrixapp.raf.device.serverAddress
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.AwaitStock
import com.pantrixapp.raf.domain.ChangeCart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.LoadCustomers
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.LoadSavedCards
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.PlaceOrder
import com.pantrixapp.raf.domain.RecentSearches
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.SearchProducts
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.WatchOrders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

/** What stands behind the domain's interfaces, and the use cases on them. */
internal val shopModule = module {
    single { ShopServer(HttpClients.shop(serverAddress, { get<LanguageRepository>().spoken.tag }), get()) }
    // Where work goes on that no page waits for: it is as long as the app.
    single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    single<LanguageRepository> { DeviceLanguages(get()) }
    single {
        val languages = get<LanguageRepository>()
        val stores = ShopStores(get(Copies), get(Own), get(Secrets))
        ShopData(get(), stores, { languages.spoken }, scope = get(), faults = get())
    }
    single { get<ShopData>().preferences }
    single { get<ShopData>().scenarios }
    single { get<ShopData>().server }
    single { get<ShopData>().stage }

    factory { LoadWeeklyShelf(get<ShopData>().products) }
    factory { LoadCatalog(get<ShopData>().products) }
    factory { SearchProducts(get<ShopData>().products) }
    factory { RecentSearches(get<ShopData>().searches) }
    factory { LoadProduct(get<ShopData>().products) }
    factory { AwaitStock(get<ShopData>().awaited) }
    factory { AddToCart(get<ShopData>().cart) }
    factory { WatchCart(get<ShopData>().cart) }
    factory { ChangeCart(get<ShopData>().cart) }
    factory { get<ShopData>().run { CheckCart(cart, products) } }
    factory { WatchCustomer(get<ShopData>().session) }
    factory { Session(get<ShopData>().session) }
    factory { get<ShopData>().run { LoadCustomers(session, orders) } }
    factory { WatchOrders(get<ShopData>().orders) }
    factory { SavedCards(get<ShopData>().payments) }
    factory { Addresses(get<ShopData>().addresses) }
    factory { LoadSavedCards(get<ShopData>().payments) }
    factory { get<ShopData>().run { PlaceOrder(session, cart, payments, orders) } }
    factory { LoadOrder(get<ShopData>().orders) }
    factory { LoadOrderedProducts(get<ShopData>().products) }
}
