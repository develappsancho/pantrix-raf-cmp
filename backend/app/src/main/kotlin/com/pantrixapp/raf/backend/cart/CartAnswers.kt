package com.pantrixapp.raf.backend.cart

import com.pantrixapp.raf.backend.catalogue.ProductAnswer
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * What a cart is changed to.
 *
 * @property merge Whether the lines are added to those the cart has. Here it has none: nothing that is told is kept.
 */
data class CartRequest(val merge: Boolean = false, val products: List<CartLineRequest> = emptyList())

/** @property quantity One of it, where nothing is said. */
data class CartLineRequest(val id: Int, val quantity: Int = 1)

/**
 * A cart that is bought as it is.
 *
 * @property userId The customer whose it is. DummyJSON tells one that is no number from one that is not there.
 */
data class OrderRequest(val userId: String? = null, val products: List<CartLineRequest> = emptyList())

data class CartAnswer(
    val id: Int,
    val products: List<CartLineAnswer>,
    val total: BigDecimal,
    val discountedTotal: BigDecimal,
    val userId: Int,
    val totalProducts: Int,
    val totalQuantity: Int
)

/** @property discountedPrice What the line costs with its discount taken off, in whole dollars, as DummyJSON has it. */
data class CartLineAnswer(
    val id: Int,
    val title: String,
    val price: BigDecimal,
    val quantity: Int,
    val total: BigDecimal,
    val discountPercentage: BigDecimal,
    val discountedPrice: BigDecimal,
    val thumbnail: String
)

/** The product as a line of a cart. */
fun ProductAnswer.toLine(quantity: Int): CartLineAnswer {
    val total = price * quantity.toBigDecimal()
    val left = BigDecimal.ONE - discountPercentage.movePointLeft(2)
    return CartLineAnswer(
        id = id,
        title = title,
        price = price,
        quantity = quantity,
        total = total,
        discountPercentage = discountPercentage,
        discountedPrice = (total * left).setScale(0, RoundingMode.HALF_UP),
        thumbnail = thumbnail
    )
}

/**
 * A cart that has these lines and no others.
 *
 * @param userId Whose it is. DummyJSON gives each cart it has to the customer of its own number.
 */
fun cartOf(id: Int, lines: List<CartLineAnswer>, userId: Int = id) = CartAnswer(
    id = id,
    products = lines,
    total = lines.sumOf { it.total },
    discountedTotal = lines.sumOf { it.discountedPrice },
    userId = userId,
    totalProducts = lines.size,
    totalQuantity = lines.sumOf { it.quantity }
)
