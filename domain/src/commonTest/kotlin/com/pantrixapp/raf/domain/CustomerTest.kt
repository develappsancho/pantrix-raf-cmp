package com.pantrixapp.raf.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class CustomerTest {
    @Test
    fun `a customer is marked by two letters and called by the first name`() {
        val marks = mapOf(
            "Emily Johnson" to ("EJ" to "Emily"),
            "Cher" to ("C" to "Cher"),
            "Ana Maria Lopez" to ("AM" to "Ana")
        )
        marks.forEach { (name, mark) ->
            val customer = sampleCustomer.copy(name = name)
            assertEquals(mark, customer.initials to customer.firstName)
        }
    }

    @Test
    fun `what is in one cart goes into another`() {
        val other = Cart(
            listOf(Cart.Line(ProductId(49), Money(599), 1), Cart.Line(ProductId(71), Money(3999), 1))
        )
        val cart = sampleCart.takingIn(other)
        assertEquals(listOf(47, 49, 53, 71), cart.lines.map { it.id.number })
        assertEquals(3, cart.quantityOf(ProductId(49)))
    }

    @Test
    fun `a language the app does not speak is English to it`() {
        assertEquals(AppLanguage.Arabic, AppLanguage.of("ar"))
        assertEquals(AppLanguage.English, AppLanguage.of("de"))
    }
}
