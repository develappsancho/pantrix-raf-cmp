package com.pantrixapp.raf.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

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

/** The products that are sold out and someone asked to be told of. It never leaves the device. */
interface AwaitedRepository {
    /** The products that are waited for, and again each time they change. */
    val products: Flow<Set<ProductId>>

    suspend fun add(id: ProductId)

    suspend fun remove(id: ProductId)
}

/**
 * The cart of whoever is in the shop: each customer has one on this device, and so has a guest. What a guest put in
 * goes along to whoever signs in. The server is told of it and is not asked.
 */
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

    /** Takes what [owner] has paid for out of their cart, whoever is in the shop by now. What came in since stays. */
    suspend fun takeOut(bought: Cart, owner: Customer?)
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
    /** The cards as they are, and again each time they change. */
    val cards: Flow<List<SavedCard>>

    suspend fun savedCards(): List<SavedCard>

    /** Keeps the last four digits and the month of a card that was written. */
    suspend fun keep(card: CardDraft)

    suspend fun forget(id: String)

    /** Asks the bank for an amount. Of a card that was written, only a test card may get here. */
    suspend fun pay(amount: Money, method: PaymentMethod): Outcome<Unit, PaymentFailure>
}

/** What was bought on this device, by each customer. */
interface OrderRepository {
    /** The orders of whoever is in the shop, the latest first, and again each time they change. */
    val orders: Flow<List<Order>>

    /** How many orders a customer has, whoever is in the shop. */
    suspend fun countOf(customer: Customer): Int

    /**
     * Keeps an order, tells the server of it, and gives it its number.
     *
     * @param owner Who has paid for it, or null for a guest. Someone else may be in the shop by now.
     */
    suspend fun place(cart: Cart, address: Address, payment: Order.Payment, owner: Customer?): Order

    /** An order by its number, or null where there is none. */
    suspend fun order(id: String): Order?
}

/** Who is in the shop. The cart and the orders are theirs from then on. */
interface SessionRepository {
    /** The customer who is signed in, or null for a guest, and again each time that changes. */
    val customers: Flow<Customer?>

    /** The customers one can sign in as. */
    suspend fun samples(): List<Customer>

    /** Asks the server to let a customer in. Once it did, the customer is in, whoever asked for it. */
    suspend fun signIn(customer: Customer): Outcome<Unit, ShopFailure>

    suspend fun signOut()

    /**
     * Asks the server whether the sign-in still holds, and renews one whose time is over. One that cannot be renewed
     * ends.
     */
    suspend fun confirm()

    /** Has the server give new keys now, for as long as a sign-in holds since. */
    suspend fun renew()
}

/** What the person has set in the app. */
interface PreferencesRepository {
    /** What is set, or null for the moment until it is read as the app is opened. */
    val preferences: StateFlow<Preferences?>

    suspend fun change(change: (Preferences) -> Preferences)
}

/** The language of the app. Where the system keeps one for each app, it has the last word on it. */
interface LanguageRepository {
    /** The language the app speaks now. */
    val spoken: AppLanguage

    /** The same, and again each time it is another one. */
    val changes: Flow<AppLanguage>

    /** Has the app speak another language. Its pages begin anew in it. */
    fun speak(language: AppLanguage)
}
