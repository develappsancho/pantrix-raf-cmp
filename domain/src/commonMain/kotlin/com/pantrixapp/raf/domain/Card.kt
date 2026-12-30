package com.pantrixapp.raf.domain

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlin.time.Instant

/**
 * The month a card is good until.
 *
 * @property month From 1 to 12.
 * @property year With its century: 2030.
 */
data class CardExpiry(val month: Int, val year: Int) {
    /** The four digits it is written in: `1230` for December 2030. */
    val digits: String get() = twoDigits(month) + twoDigits(year % CENTURY)

    /** Whether the month is over. The card is good to its last day. */
    fun isPast(day: Instant, zone: TimeZone = deviceZone()): Boolean {
        val today = day.shopDay(zone)
        return year * MONTHS + month < today.year * MONTHS + today.month.number
    }

    companion object {
        /** Reads four digits, or gives null where they are no month. */
        fun of(digits: String): CardExpiry? {
            if (digits.length != CardDraft.EXPIRY_LENGTH) return null
            val month = digits.take(2).toIntOrNull()?.takeIf { it in 1..MONTHS } ?: return null
            val year = digits.drop(2).toIntOrNull() ?: return null
            return CardExpiry(month, FIRST_YEAR + year)
        }

        private const val MONTHS = 12
        private const val CENTURY = 100
        private const val FIRST_YEAR = 2000
    }
}

/**
 * A card the shop knows already.
 *
 * @property wasDeclined Whether the bank turned it down the last time.
 */
data class SavedCard(
    val id: String,
    val lastFour: String,
    val expiry: CardExpiry,
    val tone: BayTone,
    val wasDeclined: Boolean = false
)

/** A card while it is written, in digits alone. */
data class CardDraft(val number: String = "", val expiry: String = "", val code: String = "") {
    enum class Fault {
        NumberIsShort,

        /** A number of the right length that is none of the test cards. It may be a real one, and goes nowhere. */
        NumberIsNoTestCard,
        ExpiryIsNoMonth,
        ExpiryIsPast,
        CodeIsShort
    }

    val lastFour: String get() = number.takeLast(LAST)

    fun faults(day: Instant): Set<Fault> = buildSet {
        when {
            number.length < NUMBER_LENGTH -> add(Fault.NumberIsShort)
            number !in TestCard.Numbers -> add(Fault.NumberIsNoTestCard)
        }
        val month = CardExpiry.of(expiry)
        when {
            month == null -> add(Fault.ExpiryIsNoMonth)
            month.isPast(day) -> add(Fault.ExpiryIsPast)
        }
        if (code.length < CODE_LENGTH) add(Fault.CodeIsShort)
    }

    /** What is told of a card never holds the whole of it. */
    override fun toString(): String = "CardDraft(•• $lastFour)"

    companion object {
        const val NUMBER_LENGTH = 16
        const val EXPIRY_LENGTH = 4
        const val CODE_LENGTH = 3
        private const val LAST = 4
    }
}

/** The only numbers the shop takes: those that payment providers publish for tests, and that belong to no one. */
object TestCard {
    /** The one the form comes with. */
    val Ready = CardDraft(number = "4000000000000002", expiry = "1230", code = "123")

    /** The one the bank turns down, to show what is then done. */
    const val DECLINED = "4000000000009995"

    internal val Numbers = setOf(Ready.number, DECLINED, "4242424242424242", "5555555555554444")
}
