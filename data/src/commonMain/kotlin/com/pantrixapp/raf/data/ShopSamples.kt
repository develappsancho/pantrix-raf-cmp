package com.pantrixapp.raf.data

import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.CardExpiry
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.SavedCard
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The addresses, the card and the customers the shop comes with, all of them samples. It is `files/shared/shop.json`,
 * the same file in Raf's three projects.
 */
@Serializable
internal class ShopSamples private constructor(
    private val addresses: List<Place>,
    private val cards: List<Card>,
    private val customers: List<Person>
) {
    @Serializable
    private data class Place(val id: String, val kind: Kind, val name: Words, val line: Words)

    @Serializable
    private data class Card(val id: String, val lastFour: String, val expiry: String, val tone: Tone)

    /** @property cart What they left in the cart. */
    @Serializable
    private data class Person(
        val id: Int,
        val name: String,
        val kind: CustomerKind,
        val tone: Tone,
        val orders: List<Bought> = emptyList(),
        val cart: List<KeptLine> = emptyList()
    )

    /**
     * @property address One of the addresses, by its name in the file.
     * @property lastFour The card it was paid with, or null for one that was paid at the door.
     */
    @Serializable
    private data class Bought(
        val daysAgo: Int,
        val address: String,
        val lastFour: String? = null,
        val lines: List<KeptLine>
    )

    /** The addresses in a language. */
    fun addresses(language: AppLanguage): List<Address> = addresses.map {
        Address(it.id, it.kind.kind, it.name.inLanguage(language), it.line.inLanguage(language))
    }

    /** An address of the shop's in a language, or one that a person wrote as it is. */
    fun inLanguage(address: Address, language: AppLanguage): Address =
        addresses(language).firstOrNull { it.id == address.id } ?: address

    fun cards(): List<SavedCard> = cards.mapNotNull { card ->
        CardExpiry.of(card.expiry)?.let { SavedCard(card.id, card.lastFour, it, card.tone.tone) }
    }

    fun customers(): List<Customer> = customers.map { Customer(it.id, it.name, it.kind.kind, it.tone.tone) }

    /** What a customer left in the cart, or null for a guest. */
    fun cart(customer: Int?): Cart? = customers.firstOrNull { it.id == customer }?.let { cartOf(it.cart) }

    /** What a customer had bought before, with the addresses in a language. */
    fun orders(customer: Int?, language: AppLanguage): List<SampleOrder> {
        val places = addresses(language).associateBy { it.id }
        return customers.firstOrNull { it.id == customer }?.orders.orEmpty().mapNotNull { order ->
            val payment = order.lastFour?.let(Order.Payment::Card) ?: Order.Payment.OnDelivery
            places[order.address]?.let { SampleOrder(order.daysAgo, cartOf(order.lines), it, payment) }
        }
    }

    private fun cartOf(lines: List<KeptLine>) = Cart(lines.map { it.toLine() })

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** @param text What is in `shop.json`. */
        fun of(text: String): ShopSamples = json.decodeFromString(text)
    }
}

/** What a customer is like, as the shared file and the device write it. */
@Serializable
internal enum class CustomerKind(val kind: Customer.Kind) {
    @SerialName("frequent")
    Frequent(Customer.Kind.Frequent),

    @SerialName("new")
    New(Customer.Kind.New),

    @SerialName("leaver")
    Leaver(Customer.Kind.Leaver),

    @SerialName("away")
    Away(Customer.Kind.Away)
}

/** What an address is, as the shared file and the device write it. */
@Serializable
internal enum class Kind(val kind: Address.Kind) {
    @SerialName("home")
    Home(Address.Kind.Home),

    @SerialName("work")
    Work(Address.Kind.Work),

    @SerialName("other")
    Other(Address.Kind.Other)
}

/** An address as the device keeps it. */
@Serializable
internal data class KeptAddress(val id: String, val kind: Kind, val name: String, val line: String)

internal fun KeptAddress.toAddress() = Address(id, kind.kind, name, line)

internal fun Address.toKept() = KeptAddress(id, Kind.entries.first { it.kind == kind }, name, line)
