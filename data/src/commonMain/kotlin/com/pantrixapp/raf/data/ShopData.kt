package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.data.generated.resources.Res
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * The repositories of the shop. The rest of this module is closed to the others: they see the domain's interfaces.
 *
 * @param server The shop's server.
 * @param copies Where the server's last answers are kept.
 * @param store Where what the person did is kept.
 * @param language Tells the app's language. It is asked each time: a phone changes it while the app runs.
 * @param scope Where work goes on that no page waits for: it is as long as the app.
 * @param shared Reads a file Raf's three projects share, by its name.
 * @param now The time an order is placed at.
 */
class ShopData(
    server: ShopServer,
    copies: DocumentStore,
    store: DocumentStore,
    language: () -> AppLanguage,
    scope: CoroutineScope,
    shared: suspend (name: String) -> String = { Res.readBytes("files/shared/$it").decodeToString() },
    now: () -> Instant = Clock.System::now
) {
    private val texts = Once { ProductTexts.of(shared("products.json")) }
    private val samples = Once { ShopSamples.of(shared("shop.json")) }

    val products: ProductRepository = LiveProductRepository(server, copies, texts, language)
    val searches: RecentSearchRepository = LiveRecentSearchRepository(store)
    val cart: CartRepository = LiveCartRepository(server, store, scope)
    val session: SessionRepository = LiveSessionRepository(store)
    val addresses: AddressRepository = LiveAddressRepository(samples, store, language)
    val payments: PaymentRepository = LivePaymentRepository(server, store, samples)
    val orders: OrderRepository = LiveOrderRepository(server, store, session, scope, now)
}
