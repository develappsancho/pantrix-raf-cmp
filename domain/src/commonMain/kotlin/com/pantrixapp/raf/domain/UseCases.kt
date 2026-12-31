package com.pantrixapp.raf.domain

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * What the shop shows first.
 *
 * @property counts How many products each category has, those that are not on this shelf among them.
 */
data class WeeklyShelf(val products: List<Product>, val counts: Map<ProductCategory, Int> = emptyMap())

/** The products of this week's shelf, the first of them the ones that are shown where there is little room. */
class LoadWeeklyShelf(private val products: ProductRepository) {
    suspend operator fun invoke(): Outcome<Fetched<WeeklyShelf>, ShopFailure> = products.everything().map { all ->
        val byId = all.value.associateBy { it.id }
        val counts = byId.values.groupingBy { it.category }.eachCount()
        Fetched(WeeklyShelf(Picks.mapNotNull(byId::get), counts), all.source)
    }

    companion object {
        /** What stands on the shelf this week. */
        val Picks: List<ProductId> = listOf(47, 46, 49, 71, 60, 54, 73, 45, 52, 65, 77).map(::ProductId)
    }
}

/** Every product of the shop, one shelf after the other. One out of the device's copy makes the whole an older one. */
suspend fun ProductRepository.everything(
    order: ProductOrder = ProductOrder.Popular
): Outcome<Fetched<List<Product>>, ShopFailure> {
    val answers = coroutineScope {
        listOf(ProductCategory.Home, ProductCategory.Kitchen).map { async { products(it, order) } }.awaitAll()
    }
    val shelves = answers.map { answer ->
        when (answer) {
            is Outcome.Success -> answer.value
            is Outcome.Failed -> return answer
        }
    }
    return Outcome.Success(
        Fetched(
            shelves.flatMap { it.value },
            source = shelves.map { it.source }.firstOrNull { it != Origin.Server } ?: Origin.Server
        )
    )
}

/** One of the shop's shelves, or all of them, in an order. */
class LoadCatalog(private val products: ProductRepository) {
    /** @param category The shelf, or null for all of them. */
    suspend operator fun invoke(
        category: ProductCategory?,
        order: ProductOrder = ProductOrder.Popular
    ): Outcome<Fetched<List<Product>>, ShopFailure> {
        val answer = if (category == null) products.everything(order) else products.products(category, order)
        // Again here: the server orders each shelf by itself and by English names, and a kept copy is in no order.
        return answer.map { Fetched(it.value.orderedBy(order), it.source) }
    }
}

/** The products that are called by some words, those whose name has them first. */
class SearchProducts(private val products: ProductRepository) {
    suspend operator fun invoke(words: SearchWords): Outcome<Fetched<List<Product>>, ShopFailure> =
        products.search(words).map { found ->
            val (named, others) = found.value.orderedBy(ProductOrder.Popular).partition(words::name)
            Fetched(named + others, found.source)
        }
}

/** What was looked for on this device, as it is and as it changes, and what is done with it. */
class RecentSearches(private val searches: RecentSearchRepository) {
    fun watch(): Flow<List<String>> = searches.searches

    suspend fun add(words: SearchWords) = searches.add(words)

    suspend fun clear() = searches.clear()
}

/** Waiting for a product that is sold out. */
class AwaitStock(private val awaited: AwaitedRepository) {
    /** Whether a product is waited for, and again each time that changes. */
    fun watch(id: ProductId): Flow<Boolean> = awaited.products.map { id in it }.distinctUntilChanged()

    suspend fun begin(id: ProductId) = awaited.add(id)

    /** The product is there again. */
    suspend fun end(id: ProductId) = awaited.remove(id)
}

/** One product, with what was written about it. */
class LoadProduct(private val products: ProductRepository) {
    suspend operator fun invoke(id: ProductId): Outcome<Fetched<Product>, ShopFailure> = products.product(id)

    /** The product where it was given already, for a page that goes on from another one. */
    fun known(id: ProductId): Product? = products.known(id)
}

/** Puts a product in the cart. */
class AddToCart(private val cart: CartRepository) {
    /** @return The cart since, and how many were put in: fewer than asked for where the shop has no more. */
    suspend operator fun invoke(product: Product, quantity: Int): CartChange<Int> =
        cart.change { it.adding(product, quantity) }
}

/** The cart, as it is and as it changes. */
class WatchCart(private val cart: CartRepository) {
    operator fun invoke(): Flow<Cart> = cart.carts
}

/** Changes what is in the cart. */
class ChangeCart(private val cart: CartRepository) {
    suspend fun setQuantity(id: ProductId, quantity: Int) {
        cart.change { CartChange(it.withQuantity(id, quantity), Unit) }
    }

    /** @return What went, for [putBack], or null where it was not in. */
    suspend fun remove(id: ProductId): Cart.Removed? = cart.change { it.removing(id) }.answer

    suspend fun putBack(removed: Cart.Removed) {
        cart.change { CartChange(it.puttingBack(removed), Unit) }
    }
}

/** The products in the cart as the shop has them now. The cart is brought to what there is of them. */
class CheckCart(private val cart: CartRepository, private val products: ProductRepository) {
    /** @property shortages The products there were too few of. */
    data class Answer(val products: Map<ProductId, Product>, val shortages: List<Cart.Shortage> = emptyList())

    suspend operator fun invoke(): Outcome<Answer, ShopFailure> = when (val all = products.everything()) {
        is Outcome.Failed -> all

        is Outcome.Success -> {
            val source = all.value.source
            val shop = all.value.value.associateBy { it.id }
            // What the device kept says nothing about the stock of today.
            val shortages = if (source == Origin.Server) cart.change { it.fittedTo(shop) }.answer else emptyList()
            Outcome.Success(Answer(shop, shortages))
        }
    }
}

/** The addresses, as they are and as they change, and what is done with them. */
class Addresses(private val addresses: AddressRepository) {
    fun watch(): Flow<AddressBook> = addresses.books

    suspend fun choose(id: String) = addresses.choose(id)

    suspend fun add(draft: AddressDraft) = addresses.add(draft)
}

/** The cards the shop knows already. */
class LoadSavedCards(private val payments: PaymentRepository) {
    suspend operator fun invoke(): List<SavedCard> = payments.savedCards()
}

/** Pays for the cart and places the order. What was paid for is out of the cart then. */
class PlaceOrder(
    private val session: SessionRepository,
    private val cart: CartRepository,
    private val payments: PaymentRepository,
    private val orders: OrderRepository
) {
    /**
     * @param bought What is paid for: the cart as the person saw it.
     * @param address Where it goes.
     * @param method How it is paid.
     */
    suspend operator fun invoke(bought: Cart, address: Address, method: PaymentMethod): Outcome<Order, PaymentFailure> =
        // A page that is closed does not stop a payment halfway.
        withContext(NonCancellable) {
            // The order is theirs, also where they have left the shop by the time the bank answers.
            val buyer = session.customers.first()
            val paid = when (method) {
                PaymentMethod.OnDelivery -> Outcome.Success(Unit)
                else -> payments.pay(Bill(bought).total, method)
            }
            paid.map {
                orders.place(bought, address, method.kept, buyer).also { cart.takeOut(bought, buyer) }
            }
        }
}

/** An order that was placed, by its number. */
class LoadOrder(private val orders: OrderRepository) {
    suspend operator fun invoke(id: String): Order? = orders.order(id)
}

/** What was bought in an order, in its order. A product that has left the shelf is left out. */
class LoadOrderedProducts(private val products: ProductRepository) {
    /** The products as a shelf last had them, or null where one of them was not on it since the app was opened. */
    fun listed(order: Order): List<Product>? = order.lines.map { products.listed(it.id) ?: return null }

    /** The shelves are asked for, and not each product: their copy is on the device where the server is away. */
    suspend operator fun invoke(order: Order): Outcome<List<Product>, ShopFailure> = products.everything().map { all ->
        val shop = all.value.associateBy { it.id }
        order.lines.mapNotNull { shop[it.id] }
    }
}

/** Who is in the shop, now and as it changes. */
class WatchCustomer(private val session: SessionRepository) {
    operator fun invoke(): Flow<Customer?> = session.customers
}

/** The customers one can sign in as, and how much each has bought. */
class LoadCustomers(private val session: SessionRepository, private val orders: OrderRepository) {
    suspend operator fun invoke(): List<CustomerOffer> =
        session.samples().map { CustomerOffer(it, orders.countOf(it)) }
}

/** Signing in as one of the sample customers, and out again. */
class Session(private val session: SessionRepository) {
    suspend fun signIn(customer: Customer): Outcome<Unit, ShopFailure> = session.signIn(customer)

    suspend fun signOut() = session.signOut()

    /** Asks whether the sign-in still holds. Where it could not be renewed the shop has a guest in it again. */
    suspend fun confirm() = session.confirm()

    /** Gives whoever is in the shop new keys, for as long as a sign-in holds now. */
    suspend fun renew() = session.renew()
}

/** The orders of whoever is in the shop, as they are and as they change. */
class WatchOrders(private val orders: OrderRepository) {
    operator fun invoke(): Flow<List<Order>> = orders.orders
}

/** The cards the shop knows, as they are and as they change, and what is done with them. */
class SavedCards(private val payments: PaymentRepository) {
    fun watch(): Flow<List<SavedCard>> = payments.cards

    suspend fun keep(card: CardDraft) = payments.keep(card)

    suspend fun forget(id: String) = payments.forget(id)
}
