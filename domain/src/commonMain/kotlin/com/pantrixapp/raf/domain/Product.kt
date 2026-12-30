package com.pantrixapp.raf.domain

import kotlin.jvm.JvmInline
import kotlin.math.round
import kotlin.time.Instant

/** The number the shop's server knows a product by. */
@JvmInline
value class ProductId(val number: Int)

/**
 * A thing that stands on a shelf of the shop.
 *
 * @property name The name in the app's language.
 * @property shortName A shorter name, for a narrow bay.
 * @property rating From 0 to 5.
 * @property tone The colour of the bay it stands in where it stands alone.
 * @property rank Its place in the shop's own order, by how much it is bought: the first is 0.
 */
data class Product(
    val id: ProductId,
    val name: String,
    val shortName: String = name,
    val summary: String,
    val category: ProductCategory,
    val price: Money,
    val rating: Double,
    val stock: Int,
    val photo: ProductPhoto,
    val tone: BayTone,
    val rank: Int,
    val reviews: List<Review> = emptyList(),
    val facts: ProductFacts = ProductFacts()
) {
    /** What a person is told about the stock. */
    val availability: Availability
        get() = when {
            stock <= 0 -> Availability.SoldOut
            stock <= Availability.FEW_AT_MOST -> Availability.Few(stock)
            else -> Availability.Plenty
        }

    /** The rating as it is written, with one digit after the point: a half goes up. */
    val shownRating: Double
        get() = round(rating * RATING_STEPS + ROUNDS_HALF_UP) / RATING_STEPS

    private companion object {
        const val RATING_STEPS = 10

        /** `round` takes a half to the even side, and 3.55 stands a hair under its half as a `Double`. */
        const val ROUNDS_HALF_UP = 1e-6
    }
}

sealed interface Availability {
    data object Plenty : Availability

    /** So few that their number is said. */
    data class Few(val count: Int) : Availability

    data object SoldOut : Availability

    companion object {
        /** The largest stock that is still called few. */
        internal const val FEW_AT_MOST = 10
    }
}

/** The shelves of the shop. They are two of the server's many, whose products carry no brand. */
enum class ProductCategory(val key: String) {
    Kitchen("kitchen-accessories"),
    Home("home-decoration");

    /** The product that stands for the shelf where there is room for one alone. */
    val face: ProductId
        get() = when (this) {
            Kitchen -> ProductId(71)
            Home -> ProductId(47)
        }
}

/**
 * Where a product's picture is, and what form the product has in it.
 *
 * @property large The picture's address.
 * @property aspect The width of the product over its height, without the empty room round it. A bay is laid out by it
 *   before the picture has come.
 */
data class ProductPhoto(val large: String, val aspect: Float)

/** The colour a bay of the shelf is painted in. */
enum class BayTone { Sage, Sky, Butter, Coral, Lilac }

/**
 * What someone wrote about a product.
 *
 * @property rating From 1 to 5.
 * @property words The words in the app's language where it knows them, or as they were written.
 */
data class Review(val author: String, val rating: Int, val words: String, val date: Instant)

/**
 * The measures and the promises of a product. What the server left out is null, and is not shown.
 *
 * @property width In centimetres, as are [height] and [depth].
 * @property weight In kilograms.
 */
data class ProductFacts(
    val width: Double? = null,
    val height: Double? = null,
    val depth: Double? = null,
    val weight: Double? = null,
    val warranty: Warranty? = null,
    val returns: Returns? = null
)

/** How long a product is under warranty. */
sealed interface Warranty {
    data object None : Warranty

    data class Weeks(val count: Int) : Warranty

    data class Months(val count: Int) : Warranty

    data class Years(val count: Int) : Warranty

    data object Lifetime : Warranty
}

/** How long a product may be given back. */
sealed interface Returns {
    data object None : Returns

    data class Days(val count: Int) : Returns
}
