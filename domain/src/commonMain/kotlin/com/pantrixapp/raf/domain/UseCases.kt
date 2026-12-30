package com.pantrixapp.raf.domain

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

/**
 * What the shop shows first.
 *
 * @property counts How many products each category has, those that are not on this shelf among them.
 */
data class WeeklyShelf(val products: List<Product>, val counts: Map<ProductCategory, Int> = emptyMap())

/** The products of this week's shelf, the first of them the ones that are shown where there is little room. */
class LoadWeeklyShelf(private val products: ProductRepository) {
    suspend operator fun invoke(): Outcome<Fetched<WeeklyShelf>, ShopFailure> {
        val answers = coroutineScope {
            listOf(ProductCategory.Home, ProductCategory.Kitchen)
                .map { category -> async { products.products(category) } }
                .awaitAll()
        }
        val shelves = answers.map { answer ->
            when (answer) {
                is Outcome.Success -> answer.value
                is Outcome.Failed -> return answer
            }
        }
        val all = shelves.flatMap { it.value }.associateBy { it.id }
        return Outcome.Success(
            Fetched(
                WeeklyShelf(
                    products = Picks.mapNotNull(all::get),
                    counts = all.values.groupingBy { it.category }.eachCount()
                ),
                // One half out of the device's copy makes the whole an older one.
                source = shelves.map { it.source }.firstOrNull { it != Origin.Server } ?: Origin.Server
            )
        )
    }

    companion object {
        /** What stands on the shelf this week. */
        val Picks: List<ProductId> = listOf(47, 46, 49, 71, 60, 54, 73, 45, 52, 65, 77).map(::ProductId)
    }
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

/** Who is in the shop, now and as it changes. */
class WatchCustomer(private val session: SessionRepository) {
    operator fun invoke(): Flow<Customer?> = session.customers
}
