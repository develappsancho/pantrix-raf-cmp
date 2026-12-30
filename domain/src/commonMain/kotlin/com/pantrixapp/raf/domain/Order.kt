package com.pantrixapp.raf.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlin.time.Instant

/** How an order is paid for. */
sealed interface PaymentMethod {
    /** What an order keeps of it: never more of a card than its last four digits. */
    val kept: Order.Payment

    /** A card that was written, and is one of the test cards. */
    data class Card(val card: CardDraft) : PaymentMethod {
        override val kept get() = Order.Payment.Card(card.lastFour)
    }

    data class Saved(val card: SavedCard) : PaymentMethod {
        override val kept get() = Order.Payment.Card(card.lastFour)
    }

    /** To the one who brings it. */
    data object OnDelivery : PaymentMethod {
        override val kept get() = Order.Payment.OnDelivery
    }
}

/** Why an order was not placed. */
enum class PaymentFailure {
    /** The bank said no. Nothing was taken. */
    Declined,

    /** The device has no connection. Nothing was sent, so nothing was taken. */
    Offline,

    /** It was sent, and no answer came that says what became of it. */
    Unanswered
}

/**
 * What was bought.
 *
 * @property id The number a person knows it by: `RF-2612-01`, the first of the 26th of December.
 * @property arrivesOn The day it is at the door.
 */
data class Order(
    val id: String,
    val placedAt: Instant,
    val arrivesOn: LocalDate,
    val lines: List<Cart.Line>,
    val bill: Bill,
    val address: Address,
    val payment: Payment
) {
    sealed interface Payment {
        data class Card(val lastFour: String) : Payment

        data object OnDelivery : Payment
    }

    companion object {
        /** How many working days it takes to bring it. */
        private const val WORKING_DAYS = 3

        /** The day something is brought that is ordered at a moment. */
        fun arrival(orderedAt: Instant, zone: TimeZone = deviceZone()): LocalDate =
            generateSequence(orderedAt.shopDay(zone)) { it.plus(1, DateTimeUnit.DAY) }
                .drop(1)
                .filter { it.dayOfWeek <= DayOfWeek.FRIDAY }
                .elementAt(WORKING_DAYS - 1)

        /**
         * The number of an order.
         *
         * @param day When it is placed.
         * @param before The numbers there are already. The orders of a day are counted from 1.
         */
        fun number(day: Instant, before: List<String>, zone: TimeZone = deviceZone()): String {
            val date = day.shopDay(zone)
            val start = "RF-${twoDigits(date.day)}${twoDigits(date.month.number)}-"
            val last = before.filter { it.startsWith(start) }.mapNotNull { it.removePrefix(start).toIntOrNull() }
            return start + twoDigits((last.maxOrNull() ?: 0) + 1)
        }
    }
}
