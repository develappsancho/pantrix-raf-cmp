package com.pantrixapp.raf.backend.cart

import com.pantrixapp.raf.backend.catalogue.Catalogue
import com.pantrixapp.raf.backend.common.notFound
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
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
        val lines = cart.products.mapNotNull { catalogue.find(it.id, Locale.ENGLISH)?.toLine(it.quantity) }
        return cartOf(number, lines)
    }

    private companion object {
        /** The carts one can write to. */
        val Carts = 1..50
    }
}
