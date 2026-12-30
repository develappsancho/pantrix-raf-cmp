package com.pantrixapp.raf.domain

import kotlinx.coroutines.flow.Flow

/** The shop's products. What the server gave last is kept on the device, and stands in for it when it is away. */
interface ProductRepository {
    /**
     * Every product of a category.
     *
     * @param order What the server is asked to order them by. What comes may be in another: see [orderedBy].
     */
    suspend fun products(
        category: ProductCategory,
        order: ProductOrder = ProductOrder.Popular
    ): Outcome<Fetched<List<Product>>, ShopFailure>

    /** The products that are called by some words, in no order. */
    suspend fun search(words: SearchWords): Outcome<Fetched<List<Product>>, ShopFailure>

    suspend fun product(id: ProductId): Outcome<Fetched<Product>, ShopFailure>

    /** A product as it was last given since the app was opened, or null where it was not yet. */
    fun known(id: ProductId): Product?

    /** A product as a shelf last had it since the app was opened: without what its own page says of it. */
    fun listed(id: ProductId): Product?
}

/** What was looked for last. It never leaves the device. */
interface RecentSearchRepository {
    /** What was looked for, the last first, and again each time it changes. */
    val searches: Flow<List<String>>

    /** Keeps a search, in the place of the same one before. */
    suspend fun add(words: SearchWords)

    suspend fun clear()
}

/** The cart of whoever is in the shop. The server is told of it and is not asked. */
interface CartRepository {
    /** The cart as it is, and again each time it changes. */
    val carts: Flow<Cart>

    /**
     * Changes the cart in one step: nothing else changes it in between.
     *
     * @param change What is done to it. It may say something about it.
     * @return The cart since, and what [change] said.
     */
    suspend fun <Answer> change(change: (Cart) -> CartChange<Answer>): CartChange<Answer>
}

/** Where orders go. The addresses never leave the device. */
interface AddressRepository {
    /** The addresses as they are, and again each time they or the chosen one change. */
    val books: Flow<AddressBook>

    suspend fun choose(id: String)

    /** Keeps a new address and chooses it. */
    suspend fun add(draft: AddressDraft)
}

/** The cards the shop knows, and the bank behind them. */
interface PaymentRepository {
    suspend fun savedCards(): List<SavedCard>

    /** Asks the bank for an amount. Of a card that was written, only a test card may get here. */
    suspend fun pay(amount: Money, method: PaymentMethod): Outcome<Unit, PaymentFailure>
}

/** What was bought on this device. */
interface OrderRepository {
    /** Keeps an order, tells the server of it, and gives it its number. */
    suspend fun place(cart: Cart, address: Address, payment: Order.Payment): Order

    /** An order by its number, or null where there is none. */
    suspend fun order(id: String): Order?
}

/** Who is in the shop. */
interface SessionRepository {
    /** The customer who is signed in, or null for a guest, and again each time that changes. */
    val customers: Flow<Customer?>
}
