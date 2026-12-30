package com.pantrixapp.raf.backend.cart

import com.pantrixapp.raf.backend.catalogue.Catalogue
import com.pantrixapp.raf.backend.common.Refusal
import com.pantrixapp.raf.backend.common.notFound
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.Locale

/** The carts. A change is worked out and answered, and is not kept: one customer never sees another's. */
@RestController
@RequestMapping("/carts")
class CartsController(private val catalogue: Catalogue) {
    /** A product the shop does not have is left out, as DummyJSON leaves it out. */
    @PutMapping("/{id}")
    fun change(@PathVariable id: String, @RequestBody cart: CartRequest): CartAnswer {
        val number = id.toIntOrNull()?.takeIf { it in Carts } ?: throw notFound("Cart", id)
        return cartOf(number, linesOf(cart.products))
    }

    /** An order: a new cart, whose products are bought. */
    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    fun add(@RequestBody order: OrderRequest): CartAnswer {
        val customer = customerOf(order)
        if (order.products.isEmpty()) throw Refusal(HttpStatus.BAD_REQUEST, "products can not be empty")
        if (customer !in Customers) throw notFound("User", "$customer")
        return cartOf(NEXT_CART, linesOf(order.products), userId = customer)
    }

    private fun customerOf(order: OrderRequest): Int {
        val asked = order.userId ?: throw Refusal(HttpStatus.BAD_REQUEST, "User id is required")
        return asked.toIntOrNull() ?: throw Refusal(HttpStatus.BAD_REQUEST, "Invalid user id '$asked'")
    }

    private fun linesOf(products: List<CartLineRequest>) =
        products.mapNotNull { catalogue.find(it.id, Locale.ENGLISH)?.toLine(it.quantity) }

    private companion object {
        /** The carts one can write to. */
        val Carts = 1..50

        /** The customers DummyJSON has. */
        val Customers = 1..208

        /** What DummyJSON calls every cart that is new to it: it keeps none. */
        const val NEXT_CART = 209
    }
}
