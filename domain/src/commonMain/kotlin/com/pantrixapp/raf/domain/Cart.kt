package com.pantrixapp.raf.domain

/** What a person is about to buy. */
data class Cart(val lines: List<Line> = emptyList()) {
    /** One product, and how many of it. */
    data class Line(val id: ProductId, val price: Money, val quantity: Int) {
        val total: Money get() = price * quantity
    }

    /** How many things are in it, which is not how many lines it has. */
    val count: Int get() = lines.sumOf { it.quantity }

    val total: Money get() = lines.fold(Money.Zero) { sum, line -> sum + line.total }

    val isEmpty: Boolean get() = lines.isEmpty()

    /** How many of a product are in it already. */
    fun quantityOf(id: ProductId): Int = lines.firstOrNull { it.id == id }?.quantity ?: 0

    /**
     * The cart with a product put in, or more of it. There is never more of it than the shop has.
     *
     * @return The cart since, and how many were put in: fewer than asked for, or none, where the shop has no more.
     */
    fun adding(product: Product, quantity: Int): CartChange<Int> {
        val held = quantityOf(product.id)
        val wanted = minOf(held + quantity, product.stock)
        if (quantity <= 0 || wanted <= held) return CartChange(this, 0)
        val next = if (held > 0) {
            lines.map { if (it.id == product.id) it.copy(quantity = wanted) else it }
        } else {
            lines + Line(product.id, product.price, wanted)
        }
        return CartChange(Cart(next), wanted - held)
    }

    /** The cart with another number of a product. It takes at least one: [removing] takes a product out. */
    fun withQuantity(id: ProductId, quantity: Int): Cart =
        Cart(lines.map { if (it.id == id) it.copy(quantity = maxOf(1, quantity)) else it })

    /** @return The cart without a product, and what went, for [puttingBack], or null where it was not in. */
    fun removing(id: ProductId): CartChange<Removed?> {
        val place = lines.indexOfFirst { it.id == id }
        if (place < 0) return CartChange(this, null)
        return CartChange(Cart(lines - lines[place]), Removed(lines[place], place))
    }

    /** The cart without what was bought. More of a product than that came in since, and stays. */
    fun without(bought: Cart): Cart = Cart(
        lines.mapNotNull { line ->
            val left = line.quantity - bought.quantityOf(line.id)
            if (left > 0) line.copy(quantity = left) else null
        }
    )

    /** The cart with what was taken out where it was. Where the same product has come in meanwhile, that one stays. */
    fun puttingBack(removed: Removed): Cart {
        if (quantityOf(removed.line.id) > 0) return this
        val place = minOf(removed.place, lines.size)
        return Cart(lines.take(place) + removed.line + lines.drop(place))
    }

    /** The cart with what is in another one put in as well. What comes to more than there is, [fittedTo] tells. */
    fun takingIn(other: Cart): Cart = other.lines.fold(this) { cart, line ->
        val held = cart.quantityOf(line.id)
        if (held > 0) cart.withQuantity(line.id, held + line.quantity) else Cart(cart.lines + line)
    }

    /**
     * Brings the cart to what the shop has now: its prices, and no more of a product than there is.
     *
     * @param products The products as the shop has them. A line whose product is not among them stays as it is.
     * @return The cart since, and the products there were too few of.
     */
    fun fittedTo(products: Map<ProductId, Product>): CartChange<List<Shortage>> {
        val shortages = mutableListOf<Shortage>()
        val fitted = lines.mapNotNull { line ->
            val product = products[line.id] ?: return@mapNotNull line
            val quantity = minOf(line.quantity, maxOf(0, product.stock))
            if (quantity < line.quantity) shortages += Shortage(line.id, wanted = line.quantity, left = quantity)
            if (quantity > 0) Line(line.id, product.price, quantity) else null
        }
        return CartChange(Cart(fitted), shortages)
    }

    /** A line that was taken out, and where it stood. */
    data class Removed(val line: Line, val place: Int)

    /**
     * A product the cart had more of than the shop.
     *
     * @property left How many are left, which the cart has now. 0 is a product that went out of it.
     */
    data class Shortage(val id: ProductId, val wanted: Int, val left: Int)
}

/** What a cart costs, with bringing it. */
data class Bill(val count: Int, val subtotal: Money, val shipping: Money) {
    constructor(cart: Cart) : this(
        count = cart.count,
        subtotal = cart.total,
        shipping = if (cart.isEmpty || cart.total.cents >= FreeFrom.cents) Money.Zero else Fee
    )

    val total: Money get() = subtotal + shipping

    companion object {
        /** From this sum on nothing is taken for bringing it. */
        val FreeFrom = Money(5000)
        val Fee = Money(499)
    }
}

/** A cart since something was done to it, and what that said: how many went in, what was taken out. */
data class CartChange<out Answer>(val cart: Cart, val answer: Answer)
