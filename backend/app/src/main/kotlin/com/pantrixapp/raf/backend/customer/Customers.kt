package com.pantrixapp.raf.backend.customer

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.security.SecureRandom
import java.util.Base64

/** One of DummyJSON's sample customers. There is no such person. */
data class Customer(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val image: String
)

/**
 * The four customers the shop is walked as.
 *
 * Their passwords are made as the server begins, and are written nowhere: whoever comes in as one of them asks for the
 * password with the account, as at DummyJSON.
 */
@Component
class Customers(mapper: JsonMapper) {
    private val people = mapper.readValue<List<Customer>>(ClassPathResource("customers.json").inputStream)
    private val passwords = people.associate { it.id to newPassword() }

    fun find(id: Int): Customer? = people.firstOrNull { it.id == id }

    fun passwordOf(customer: Customer): String = passwords.getValue(customer.id)

    /** The customer a name and a password belong to, or null where they belong to none. */
    fun letIn(username: String, password: String): Customer? =
        people.firstOrNull { it.username == username && passwordOf(it) == password }

    private fun newPassword(): String {
        val bytes = ByteArray(PASSWORD_BYTES).also(SecureRandom()::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private companion object {
        const val PASSWORD_BYTES = 12
    }
}
