package com.pantrixapp.raf.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The way of an order from the shop to the door. */
enum class OrderStep {
    /** The shop has it. */
    Received,

    /** It has left the shelf. */
    OffTheShelf,

    /** It is out with who brings it. */
    OnTheRound,
    Delivered
}

/**
 * When the order comes to a step.
 *
 * No one brings an order of a sample shop: its way is told by the clock. It leaves the shelf within half an hour, goes
 * out in the morning of its day, and is there after noon.
 */
fun Order.timeOf(step: OrderStep, zone: TimeZone = deviceZone()): Instant = when (step) {
    OrderStep.Received -> placedAt
    OrderStep.OffTheShelf -> placedAt + 28.minutes
    OrderStep.OnTheRound -> arrivesOn.at(hour = 8, zone)
    OrderStep.Delivered -> arrivesOn.at(hour = 14, zone)
}

/** The step the order has come to at a time. */
fun Order.stepAt(now: Instant, zone: TimeZone = deviceZone()): OrderStep =
    OrderStep.entries.lastOrNull { timeOf(it, zone) <= now } ?: OrderStep.Received

fun Order.isDeliveredAt(now: Instant, zone: TimeZone = deviceZone()): Boolean = stepAt(now, zone) == OrderStep.Delivered

private fun LocalDate.at(hour: Int, zone: TimeZone): Instant = atTime(hour, minute = 0).toInstant(zone)
