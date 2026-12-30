package com.pantrixapp.raf.domain

/**
 * What a list of products is ordered by.
 *
 * @property key Its name for a test.
 */
enum class ProductOrder(val key: String) {
    /** The shop's own order: what is bought most comes first. */
    Popular("popular"),
    Cheapest("cheapest"),
    Dearest("dearest"),
    BestRated("bestRated"),

    /** By the name in the app's language. */
    Name("name")
}

/**
 * Which products of a list are shown.
 *
 * @property most What a product costs at the most, or null for any price.
 * @property leastRating What it is rated at the least, or null for any rating.
 */
data class ProductFilter(
    val most: Money? = null,
    val leastRating: Int? = null,
    val isInStockOnly: Boolean = false
) {
    /** Whether every product is shown. */
    val isEmpty: Boolean get() = this == ProductFilter()

    fun lets(product: Product): Boolean = when {
        most != null && product.price > most -> false
        leastRating != null && product.shownRating < leastRating -> false
        else -> !isInStockOnly || product.availability != Availability.SoldOut
    }
}

/** The same products in an order. Two that are equal in it stand as the shop has them. */
fun List<Product>.orderedBy(order: ProductOrder): List<Product> {
    val shops = compareBy<Product> { it.rank }
    return sortedWith(
        when (order) {
            ProductOrder.Popular -> shops
            ProductOrder.Cheapest -> compareBy<Product> { it.price }.then(shops)
            ProductOrder.Dearest -> compareByDescending<Product> { it.price }.then(shops)
            ProductOrder.BestRated -> compareByDescending<Product> { it.shownRating }.then(shops)
            ProductOrder.Name -> compareBy<Product, String>(AsInADictionary) { it.name }.then(shops)
        }
    )
}

/**
 * From the least to the most that can be asked for as a price, in whole dollars, or null where there is nothing to
 * choose between.
 */
val List<Product>.priceSteps: IntRange?
    get() {
        val least = minOfOrNull { it.price.dollarsUp } ?: return null
        val most = maxOf { it.price.dollarsUp }
        return if (least < most) least..most else null
    }
