package com.pantrixapp.raf.domain

import kotlin.jvm.JvmInline

/**
 * An amount in the shop's one currency, the US dollar.
 *
 * It is counted in cents: a sum of prices never picks up the error a `Double` would.
 */
@JvmInline
value class Money(val cents: Int) : Comparable<Money> {
    /** The amount in dollars, for a formatter to write. */
    val dollars: Double get() = cents / CENTS_IN_DOLLAR

    operator fun plus(other: Money): Money = Money(cents + other.cents)

    operator fun times(count: Int): Money = Money(cents * count)

    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    companion object {
        val Zero: Money = Money(0)
        private const val CENTS_IN_DOLLAR = 100.0
    }
}
