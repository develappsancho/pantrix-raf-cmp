package com.pantrixapp.raf.domain

import kotlinx.coroutines.flow.Flow

/** The shop's products. What the server gave last is kept on the device, and stands in for it when it is away. */
interface ProductRepository {
    /** Every product of a category. */
    suspend fun products(category: ProductCategory): Outcome<Fetched<List<Product>>, ShopFailure>

    suspend fun product(id: ProductId): Outcome<Fetched<Product>, ShopFailure>

    /** A product as it was last given since the app was opened, or null where it was not yet. */
    fun known(id: ProductId): Product?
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

/** Who is in the shop. */
interface SessionRepository {
    /** The customer who is signed in, or null for a guest, and again each time that changes. */
    val customers: Flow<Customer?>
}
