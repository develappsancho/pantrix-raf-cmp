package com.pantrixapp.raf.core.designsystem.words

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A module's words in each language the app speaks: an interface of its own, `…Words`, with an object for each.
 *
 * They are Kotlin and not Compose's `strings.xml`. Those take the language of the platform and not of the theme, which
 * Pantrix UI's own words are in, and in a browser they are not there as the first moment is drawn. A word that is not
 * written in one of the languages does not compile.
 */
class Localized<out Words>(private val english: Words, private val turkish: Words, private val arabic: Words) {
    /** The words in the theme's language. */
    val current: Words
        @Composable
        @ReadOnlyComposable
        get() = of(AppLanguage.of(PantrixTheme.locale.languageTag))

    fun of(language: AppLanguage): Words = when (language) {
        AppLanguage.English -> english
        AppLanguage.Turkish -> turkish
        AppLanguage.Arabic -> arabic
    }
}

/** The form of a word that Arabic has for a count, by the rules of Unicode's CLDR. */
@Suppress("LongParameterList")
fun arabicCount(
    count: Int,
    zero: String,
    one: String,
    two: String,
    few: String,
    many: String,
    other: String
): String = when (count) {
    0 -> zero

    1 -> one

    2 -> two

    else -> when (count % 100) {
        in 3..10 -> few
        in 11..99 -> many
        else -> other
    }
}
