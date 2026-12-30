package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.Money
import com.pantrixui.foundation.theme.PantrixTheme

/** The amount as a price is written in the theme's language: `$49.99`, `49,99 $`. */
@Composable
@ReadOnlyComposable
fun Money.text(): String =
    shopWords.current.price(PantrixTheme.strings.decimal(dollars, minFractionDigits = 2))

/** The amount without its cents, for a step of a scale: `$50`, `50 $`. */
@Composable
@ReadOnlyComposable
fun Money.roundText(): String = shopWords.current.price(PantrixTheme.strings.number(wholeDollars))
