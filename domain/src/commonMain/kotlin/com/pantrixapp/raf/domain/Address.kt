package com.pantrixapp.raf.domain

/**
 * Where an order goes. The shop's own are sample ones, and no real one is asked for.
 *
 * @property name What the person calls it.
 * @property line The street, the number and the rest, in one line.
 */
data class Address(val id: String, val kind: Kind, val name: String, val line: String) {
    enum class Kind { Home, Work, Other }
}

/** The addresses there are, and the one that is chosen. */
data class AddressBook(val addresses: List<Address> = emptyList(), val chosen: Address? = null)

/** An address while it is written. */
data class AddressDraft(
    val name: String = "",
    val street: String = "",
    val city: String = "",
    val postcode: String = ""
) {
    enum class Part { Name, Street, City, Postcode }

    /** The parts that are not written as they have to be. */
    val faults: Set<Part> get() = Part.entries.filterNotTo(mutableSetOf(), ::isRight)

    /** The address it comes to. */
    fun toAddress(id: String): Address =
        Address(id, Address.Kind.Other, name.trim(), "${street.trim()}, ${city.trim()} $postcode")

    private fun isRight(part: Part): Boolean = when (part) {
        Part.Name -> name.isNotBlank()
        Part.Street -> street.isNotBlank()
        Part.City -> city.isNotBlank()
        Part.Postcode -> postcode.length == POSTCODE_LENGTH && postcode.all { it in '0'..'9' }
    }

    companion object {
        const val POSTCODE_LENGTH = 5
    }
}
