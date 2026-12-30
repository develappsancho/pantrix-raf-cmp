package com.pantrixapp.raf.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** Where the device is. It is asked each time: a phone is taken along. */
fun deviceZone(): TimeZone = TimeZoneContext.System.currentTimeZone()

/** The day of a moment, in the calendar the shop counts in, whichever one the device shows. */
fun Instant.shopDay(zone: TimeZone = deviceZone()): LocalDate = toLocalDateTime(zone).date

internal fun twoDigits(number: Int): String = number.toString().padStart(2, '0')
