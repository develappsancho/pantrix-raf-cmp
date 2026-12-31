package com.pantrixapp.raf.feature.orders.pages.order.views.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import com.pantrixapp.raf.core.designsystem.parts.dayText
import com.pantrixapp.raf.core.designsystem.theme.LocalCountsTo24Hours
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderStep
import com.pantrixapp.raf.domain.deviceZone
import com.pantrixapp.raf.domain.isDeliveredAt
import com.pantrixapp.raf.domain.shopDay
import com.pantrixapp.raf.domain.timeOf
import com.pantrixapp.raf.feature.orders.OrdersWords
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixui.foundation.l10n.PantrixStrings
import com.pantrixui.foundation.theme.PantrixTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** How the days and the times of an order are said, beside the time they are looked at. */
internal class OrderTimes(
    val now: Instant,
    private val words: OrdersWords,
    private val strings: PantrixStrings,
    private val countsTo24Hours: Boolean,
    private val zone: TimeZone
) {
    private val today = now.shopDay(zone)

    /** `Today`, `Yesterday`, `December 18`. */
    fun day(moment: Instant): String = when (val day = moment.shopDay(zone)) {
        today -> words.today
        today.minus(1, DateTimeUnit.DAY) -> words.yesterday
        else -> date(day)
    }

    /** `At your door on Wednesday`, or that it is there. */
    fun title(order: Order): String = when {
        order.isDeliveredAt(now, zone) -> words.delivered
        order.arrivesOn == today -> words.arrivesToday
        order.arrivesOn == today.plus(1, DateTimeUnit.DAY) -> words.arrivesTomorrow
        else -> words.arrivesOn(strings.weekday(order.arrivesOn.dayOfWeek.isoDayNumber))
    }

    /** When an order came to a step, or is to come: `Today, 8:42 AM`, `In the morning of December 30`. */
    @Composable
    @ReadOnlyComposable
    fun time(step: OrderStep, order: Order): String {
        val time = order.timeOf(step, zone)
        return when {
            time > now && step == OrderStep.OnTheRound -> words.inTheMorning(date(order.arrivesOn))
            time > now && step == OrderStep.Delivered -> order.arrivesOn.dayText()
            else -> words.pair(day(time), hour(time))
        }
    }

    private fun hour(moment: Instant): String =
        moment.toLocalDateTime(zone).run { strings.time(hour, minute, is24Hour = countsTo24Hours) }

    private fun date(day: LocalDate): String = words.date(strings.number(day.day), strings.longMonth(day.month.number))
}

@Composable
internal fun rememberOrderTimes(now: Instant): OrderTimes {
    val words = ordersWords.current
    val strings = PantrixTheme.strings
    val countsTo24Hours = LocalCountsTo24Hours.current
    return remember(now, words, strings, countsTo24Hours) {
        OrderTimes(now, words, strings, countsTo24Hours, deviceZone())
    }
}
