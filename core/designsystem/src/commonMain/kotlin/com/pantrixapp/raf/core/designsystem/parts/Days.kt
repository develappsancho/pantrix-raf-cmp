package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixui.foundation.theme.PantrixTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number

/** The day with its name, as the theme's language writes it: `Wednesday, December 30`, `30 Aralık Çarşamba`. */
@Composable
@ReadOnlyComposable
fun LocalDate.dayText(): String {
    val strings = PantrixTheme.strings
    return shopWords.current.day(
        weekday = strings.weekday(dayOfWeek.isoDayNumber),
        day = strings.number(day),
        month = strings.longMonth(month.number)
    )
}
