package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.analytics.NoMeasuring
import com.pantrixapp.raf.domain.AddToCart
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AddressRepository
import com.pantrixapp.raf.domain.Addresses
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CartChange
import com.pantrixapp.raf.domain.CartRepository
import com.pantrixapp.raf.domain.ChangeCart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.LoadSavedCards
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.PaymentMethod
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.PlaceOrder
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.RecentSearchRepository
import com.pantrixapp.raf.domain.RecentSearches
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.domain.SearchProducts
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.domain.sampleWork
import com.pantrixapp.raf.feature.cart.pages.cart.CartViewModel
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogViewModel
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutViewModel
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedViewModel
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverViewModel
import com.pantrixapp.raf.feature.product.pages.product.ProductViewModel
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsViewModel
import com.pantrixapp.raf.feature.search.pages.search.SearchViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlin.time.Clock

/** The whole shop in memory, with what the previews and the app's own tests show: no server, no file. */
internal class SampleShop(
    cart: Cart = Cart().adding(sampleLamp(), 4).cart,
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
    }

    private val session = object : SessionRepository {
        override val customers: Flow<Customer?> = flowOf(Customer(1, "Emily Johnson"))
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
        override suspend fun savedCards(): List<SavedCard> = listOf(sampleCard)

        override suspend fun pay(amount: Money, method: PaymentMethod): Outcome<Unit, PaymentFailure> = bank()
    }

    private val orders = object : OrderRepository {
        private var placed: Order? = null

        override suspend fun place(cart: Cart, address: Address, payment: Order.Payment): Order =
            sampleOrder.copy(lines = cart.lines, bill = Bill(cart), address = address, payment = payment)
                .also { placed = it }

        override suspend fun order(id: String): Order? = (placed ?: sampleOrder).takeIf { it.id == id }
    }

    private val searches = object : RecentSearchRepository {
        private val held = MutableStateFlow(listOf("pan", "table lamp", "plant pot"))
        override val searches: Flow<List<String>> = held

        override suspend fun add(words: SearchWords) = held.update { listOf(words.text) + (it - words.text) }

        override suspend fun clear() = held.update { emptyList() }
    }

    val watchCart = WatchCart(carts)
    private val checkCart = CheckCart(carts, products)

    fun discover() = DiscoverViewModel(LoadWeeklyShelf(products), WatchCustomer(session), NoMeasuring)

    fun search() = SearchViewModel(
        LoadCatalog(products),
        SearchProducts(products),
        RecentSearches(searches),
        NoMeasuring
    )

    fun catalog(category: ProductCategory?) =
        CatalogViewModel(category, LoadCatalog(products), AddToCart(carts), NoMeasuring)

    fun product(number: Int) =
        ProductViewModel(number, LoadProduct(products), AddToCart(carts), watchCart, NoMeasuring)

    fun reviews(number: Int) = ReviewsViewModel(number, LoadProduct(products))

    fun cart() = CartViewModel(watchCart, checkCart, ChangeCart(carts), Addresses(addresses))

    fun checkout() = CheckoutViewModel(
        watchCart,
        checkCart,
        Addresses(addresses),
        LoadSavedCards(payments),
        PlaceOrder(carts, payments, orders),
        NoMeasuring,
        NoMeasuring,
        Clock.System
    )

    fun ordered(number: String) = OrderedViewModel(number, LoadOrder(orders), LoadOrderedProducts(products))
}
