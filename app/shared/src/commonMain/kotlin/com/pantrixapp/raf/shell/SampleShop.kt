package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.analytics.NoMeasuring
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.AppVersion
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.AwaitStock
import com.pantrixapp.raf.domain.AwaitedRepository
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.ChangeCart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.LoadCustomers
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.LoadSavedCards
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.MeasuringServer
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.PlaceOrder
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.RecentSearches
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.SearchProducts
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.ServerRepository
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.Stage
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.WatchOrders
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.domain.sampleOffers
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.domain.sampleOrders
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.domain.sampleWork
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlin.time.Clock
import kotlin.time.Instant

/** The whole shop in memory, with what the previews and the app's own tests show: no server, no file. */
internal class SampleShop(
    cart: Cart = Cart().adding(sampleLamp(), 4).cart,
    /** Who is in it, or null for a guest. */
    customer: Customer? = sampleCustomer,
    /** What is set in the stockroom. Nothing of it happens here. */
    set: Set<Scenario> = emptySet(),
    /** What the bank says, and when. */
    private val bank: suspend () -> Outcome<Unit, PaymentFailure> = { Outcome.Success(Unit) }
) {
    private val products = object : ProductRepository {
        override suspend fun products(
            category: ProductCategory,
            order: ProductOrder
        ): Outcome<Fetched<List<Product>>, ShopFailure> =
            Outcome.Success(Fetched(all.filter { it.category == category }))

        override suspend fun search(words: SearchWords): Outcome<Fetched<List<Product>>, ShopFailure> =
            Outcome.Success(Fetched(all.filter(words::name)))

        override suspend fun product(id: ProductId): Outcome<Fetched<Product>, ShopFailure> =
            known(id)?.let { Outcome.Success(Fetched(it)) } ?: Outcome.Failed(ShopFailure.NotFound)

        override fun known(id: ProductId): Product? = (listOf(sampleLamp()) + all).firstOrNull { it.id == id }

        override fun listed(id: ProductId): Product? = all.firstOrNull { it.id == id }

        private val all = (sampleCatalog + sampleShelf).distinctBy { it.id }
            .mapIndexed { rank, product -> product.copy(rank = rank) }
    }

    private val carts = object : CartRepository {
        private val held = MutableStateFlow(cart)
        override val carts: Flow<Cart> = held

        override suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer> =
            change(held.value).also { held.value = it.cart }

        override suspend fun takeOut(bought: Cart, owner: Customer?) = held.update { it.without(bought) }
    }

    private val session = object : SessionRepository {
        private val held = MutableStateFlow(customer)
        override val customers: Flow<Customer?> = held

        override suspend fun samples(): List<Customer> = sampleOffers.map { it.customer }

        override suspend fun signIn(customer: Customer): Outcome<Unit, ShopFailure> {
            held.value = customer
            return Outcome.Success(Unit)
        }

        override suspend fun signOut() {
            held.value = null
        }

        override suspend fun confirm() = Unit

        override suspend fun renew() = Unit
    }

    private val addresses = object : AddressRepository {
        private val held = MutableStateFlow(AddressBook(listOf(sampleHome, sampleWork), sampleHome))
        override val books: Flow<AddressBook> = held

        override suspend fun choose(id: String) =
            held.update { book -> book.copy(chosen = book.addresses.first { it.id == id }) }

        override suspend fun add(draft: AddressDraft) = held.update { book ->
            val address = draft.toAddress("new-${book.addresses.size}")
            AddressBook(book.addresses + address, address)
        }
    }

    private val payments = object : PaymentRepository {
        private val held = MutableStateFlow(listOf(sampleCard))
        override val cards: Flow<List<SavedCard>> = held

        override suspend fun savedCards(): List<SavedCard> = held.value

        override suspend fun keep(card: CardDraft) =
            held.update { it + sampleCard.copy(id = card.lastFour, lastFour = card.lastFour) }

        override suspend fun forget(id: String) = held.update { cards -> cards.filter { it.id != id } }

        override suspend fun pay(amount: Money, method: PaymentMethod): Outcome<Unit, PaymentFailure> = bank()
    }

    private val orders = object : OrderRepository {
        private val held = MutableStateFlow(if (customer == null) emptyList() else sampleOrders)
        override val orders: Flow<List<Order>> = held

        override suspend fun countOf(customer: Customer): Int =
            sampleOffers.first { it.customer.id == customer.id }.orderCount

        override suspend fun place(cart: Cart, address: Address, payment: Order.Payment, owner: Customer?): Order =
            sampleOrder.copy(lines = cart.lines, bill = Bill(cart), address = address, payment = payment)
                .also { order -> held.update { orders -> listOf(order) + orders.filter { it.id != order.id } } }

        override suspend fun order(id: String): Order? = held.value.firstOrNull { it.id == id }
    }

    private val searches = object : RecentSearchRepository {
        private val held = MutableStateFlow(listOf("pan", "table lamp", "plant pot"))
        override val searches: Flow<List<String>> = held

        override suspend fun add(words: SearchWords) = held.update { listOf(words.text) + (it - words.text) }

        override suspend fun clear() = held.update { emptyList() }
    }

    private val awaited = object : AwaitedRepository {
        private val held = MutableStateFlow(emptySet<ProductId>())
        override val products: Flow<Set<ProductId>> = held

        override suspend fun add(id: ProductId) = held.update { it + id }

        override suspend fun remove(id: ProductId) = held.update { it - id }
    }

    private val settings = object : PreferencesRepository {
        override val preferences = MutableStateFlow(Preferences(Appearance.Light, allowsMeasuring = true))

        override suspend fun change(change: (Preferences) -> Preferences) = preferences.update(change)
    }

    private val languages = object : LanguageRepository {
        override val spoken = AppLanguage.English
        override val changes: Flow<AppLanguage> = flowOf(spoken)

        override fun speak(language: AppLanguage) = Unit
    }

    val scenarios = object : ScenarioRepository {
        override val scenarios = MutableStateFlow<Set<Scenario>?>(set)

        override suspend fun set(scenario: Scenario, isOn: Boolean) =
            scenarios.update { if (isOn) it.orEmpty() + scenario else it.orEmpty() - scenario }

        override suspend fun clear() = scenarios.update { emptySet() }
    }

    private val server = object : ServerRepository {
        private var written: MeasuringServer? = null

        override suspend fun current(): MeasuringServer? = written

        override suspend fun set(server: MeasuringServer?) {
            written = server
        }
    }

    val watchCart = WatchCart(carts)
    val watchCustomer = WatchCustomer(session)
    private val savedCards = SavedCards(payments)
    private val checkCart = CheckCart(carts, products)

    fun discover() = DiscoverViewModel(LoadWeeklyShelf(products), watchCustomer, NoMeasuring)

    fun search() = SearchViewModel(
        LoadCatalog(products),
        SearchProducts(products),
        RecentSearches(searches),
        NoMeasuring,
        PageMemory.Short()
    )

    fun catalog(category: ProductCategory?) =
        CatalogViewModel(
            category,
            LoadCatalog(products),
            AddToCart(carts),
            NoMeasuring,
            Stage.Quiet,
            PageMemory.Short()
        )

    fun product(number: Int) =
        ProductViewModel(
            number,
            LoadProduct(products),
            AwaitStock(awaited),
            AddToCart(carts),
            watchCart,
            NoMeasuring,
            Stage.Quiet
        )

    fun reviews(number: Int) = ReviewsViewModel(number, LoadProduct(products))

    fun cart() = CartViewModel(watchCart, checkCart, ChangeCart(carts), Addresses(addresses), watchCustomer)

    fun checkout() = CheckoutViewModel(
        watchCart,
        checkCart,
        Addresses(addresses),
        LoadSavedCards(payments),
        PlaceOrder(session, carts, payments, orders),
        NoMeasuring,
        NoMeasuring,
        Clock.System
    )

    fun ordered(number: String) = OrderedViewModel(number, LoadOrder(orders), LoadOrderedProducts(products))

    /** On the day the boards were drawn for. */
    private val today = object : Clock {
        override fun now(): Instant = sampleTime(day = 26)
    }

    fun orders() = OrdersViewModel(WatchOrders(orders), LoadCatalog(products), today, Stage.Quiet)

    fun order(number: String) = OrderViewModel(number, LoadOrder(orders), LoadOrderedProducts(products), today)

    fun signIn() = SignInViewModel(LoadCustomers(session, orders), Session(session))

    fun account() = AccountViewModel(
        watchCustomer,
        WatchOrders(orders),
        savedCards,
        Session(session),
        settings,
        languages,
        AppVersion("1.0.0")
    )

    fun cards() = CardsViewModel(savedCards, Clock.System)

    fun stockroom() = StockroomViewModel(scenarios, watchCustomer, Session(session), settings, server)
}
