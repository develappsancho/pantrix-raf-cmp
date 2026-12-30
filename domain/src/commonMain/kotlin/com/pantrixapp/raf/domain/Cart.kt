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
}

/** A cart since something was done to it, and what that said: how many went in, what was taken out. */
data class CartChange<out Answer>(val cart: Cart, val answer: Answer)
