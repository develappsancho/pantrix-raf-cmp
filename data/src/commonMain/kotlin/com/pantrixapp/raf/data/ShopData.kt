package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.network.ShopServer
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.data.generated.resources.Res
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Where the shop keeps what it knows.
 *
 * @property copies The server's last answers. The system may empty it.
 * @property store What the person did.
 * @property secrets The keys of a sign-in, so that no one else reads them.
 */
class ShopStores(val copies: DocumentStore, val store: DocumentStore, val secrets: DocumentStore)

/**
 * The repositories of the shop. The rest of this module is closed to the others: they see the domain's interfaces.
 *
 * @param server The shop's server.
 * @param stores Where what it knows is kept.
 * @param language Tells the app's language. It is asked each time: a phone changes it while the app runs.
 * @param scope Where work goes on that no page waits for: it is as long as the app.
 * @param shared Reads a file Raf's three projects share, by its name.
 * @param now The time an order is placed at.
 */
class ShopData(
    server: ShopServer,
    stores: ShopStores,
    language: () -> AppLanguage,
    scope: CoroutineScope,
    shared: suspend (name: String) -> String = { Res.readBytes("files/shared/$it").decodeToString() },
    now: () -> Instant = Clock.System::now
) {
    private val texts = Once { ProductTexts.of(shared("products.json")) }
    private val samples = Once { ShopSamples.of(shared("shop.json")) }

    private val store = stores.store

    private val people = LiveSessionRepository(server, store, stores.secrets, samples, ::handOver)
    private val carts = LiveCartRepository(server, store, samples, people::current, scope)
    private val bought =
        LiveOrderRepository(store, { samples.get().orders(it, language()) }, people::current, now) { order ->
            scope.launch { server.ask { tellOrder(order) } }
        }

    val products: ProductRepository = LiveProductRepository(server, stores.copies, texts, language)
    val searches: RecentSearchRepository = LiveRecentSearchRepository(store)
    val session: SessionRepository = people
    val cart: CartRepository = carts
    val orders: OrderRepository = bought
    val addresses: AddressRepository = LiveAddressRepository(samples, store, language)
    val payments: PaymentRepository = LivePaymentRepository(server, store, samples)
    val preferences: PreferencesRepository = LivePreferencesRepository(store, scope)

    /** What is theirs waits for whoever comes in. */
    private suspend fun handOver(customer: Customer?) {
        carts.handTo(customer)
        bought.handTo(customer)
    }
}
