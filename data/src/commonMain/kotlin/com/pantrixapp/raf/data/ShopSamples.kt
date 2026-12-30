package com.pantrixapp.raf.data

import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.CardExpiry
import com.pantrixapp.raf.domain.SavedCard
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The addresses and the card the shop comes with, all of them samples. It is `files/shared/shop.json`, the same file in
 * Raf's three projects. It has the sample customers too, whom no one reads yet.
 */
@Serializable
internal class ShopSamples private constructor(private val addresses: List<Place>, private val cards: List<Card>) {
    @Serializable
    private data class Place(val id: String, val kind: Kind, val name: Words, val line: Words)

    @Serializable
    private data class Card(val id: String, val lastFour: String, val expiry: String, val tone: Tone)

    /** The addresses in a language. */
    fun addresses(language: AppLanguage): List<Address> = addresses.map {
        Address(it.id, it.kind.kind, it.name.inLanguage(language), it.line.inLanguage(language))
    }

    fun cards(): List<SavedCard> = cards.mapNotNull { card ->
        CardExpiry.of(card.expiry)?.let { SavedCard(card.id, card.lastFour, it, card.tone.tone) }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** @param text What is in `shop.json`. */
        fun of(text: String): ShopSamples = json.decodeFromString(text)
    }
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
