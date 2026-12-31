package com.pantrixapp.raf.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.generated.resources.Res
import com.pantrixapp.raf.core.designsystem.generated.resources.bricolage_grotesque
import com.pantrixapp.raf.core.designsystem.generated.resources.figtree
import com.pantrixapp.raf.core.designsystem.generated.resources.jetbrains_mono
import com.pantrixapp.raf.core.designsystem.generated.resources.readex_pro
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.typography.PantrixFont
import com.pantrixui.foundation.token.typography.PantrixTypeface
import com.pantrixui.foundation.token.typography.PantrixTypography
import com.pantrixui.foundation.token.typography.rememberPantrixFontFamily
import org.jetbrains.compose.resources.FontResource

/** Raf's type scale. Arabic has a typeface of its own, whose letters are taller in the same size. */
@Composable
internal fun rememberRafTypography(language: AppLanguage): PantrixTypography {
    val isArabic = language == AppLanguage.Arabic
    val text = rememberPantrixFontFamily(if (isArabic) ReadexPro else Figtree)
    val heading = rememberPantrixFontFamily(if (isArabic) ReadexPro else Bricolage)
    val code = rememberPantrixFontFamily(JetBrainsMono)
    return remember(isArabic, text, heading, code) { rafTypography(isArabic, text, heading, code) }
}

private fun rafTypography(
    isArabic: Boolean,
    text: FontFamily,
    heading: FontFamily,
    code: FontFamily
): PantrixTypography {
    fun title(size: Int, arabic: Int, line: Int, spacing: Double) = TextStyle(
        fontFamily = heading,
        fontWeight = if (isArabic) FontWeight.SemiBold else FontWeight.Bold,
        fontSize = (if (isArabic) arabic else size).sp,
        lineHeight = line.sp,
        letterSpacing = (if (isArabic) 0.0 else spacing).sp,
        lineHeightStyle = WholeLines
    )

    fun words(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontFamily = text,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        // Prices under one another stand in columns.
        fontFeatureSettings = "tnum",
        lineHeightStyle = WholeLines
    )
    return PantrixTypography(
        display = title(36, arabic = 32, line = 42, spacing = -0.9),
        headline = title(30, arabic = 27, line = 36, spacing = -0.6),
        title = title(22, arabic = 20, line = 28, spacing = -0.3),
        callout = words(16, line = 20, weight = FontWeight.Bold),
        body = words(15, line = 22),
        label = words(14, line = 20, weight = FontWeight.SemiBold),
        footnote = words(13, line = 18),
        caption = words(11, line = 14, weight = FontWeight.SemiBold),
        code = TextStyle(
            fontFamily = code,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    )
}

/**
 * A line is as high as the scale says, the first and the last as well, with its letters in the middle of it: the boards
 * are drawn so. Compose cuts the room over the first line and under the last one away otherwise.
 */
private val WholeLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** A title inside a page: over a part of it, or in its bar. The scale has no step between `title` and `callout`. */
val PantrixTypography.subtitle: TextStyle
    get() = title.copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.SemiBold
    )

/** A price in a list, and a sum at the end of a line. */
val PantrixTypography.price: TextStyle
    get() = title.copy(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp)

/** `body` for words of one line, in a row or under a title. */
val PantrixTypography.line: TextStyle get() = body.copy(lineHeight = 20.sp)

/** [line] for what stands out in a row. */
val PantrixTypography.strongBody: TextStyle get() = line.copy(fontWeight = FontWeight.SemiBold)

/** `footnote` for a name. */
val PantrixTypography.strongFootnote: TextStyle get() = footnote.copy(fontWeight = FontWeight.SemiBold)

/** The theme's type, for a screen that reads several of Raf's own styles. */
val type: PantrixTypography
    @Composable
    @ReadOnlyComposable
    get() = PantrixTheme.typography

private val Weights =
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)

private val ReadexPro = variable(Res.font.readex_pro)
private val Figtree = variable(Res.font.figtree, fallbacks = ReadexPro.fonts)
private val Bricolage = variable(Res.font.bricolage_grotesque, fallbacks = ReadexPro.fonts)

/** An order's number, in the letters and digits it can have: a browser has no such typeface of its own. */
private val JetBrainsMono = PantrixTypeface(listOf(PantrixFont(Res.font.jetbrains_mono, FontWeight.Medium)))

/** The typefaces of a language, for a browser to wait for: it draws no letter before its typeface has come. */
fun rafTypefaces(language: AppLanguage): List<PantrixTypeface> =
    (if (language == AppLanguage.Arabic) listOf(ReadexPro) else listOf(Figtree, Bricolage)) + JetBrainsMono

/**
 * A variable font, one file for every weight.
 *
 * @param fallbacks Where a letter it does not have is taken from. A browser would fetch one from Google.
 */
private fun variable(font: FontResource, fallbacks: List<PantrixFont> = emptyList()) =
    PantrixTypeface(Weights.map { PantrixFont(font, it) }, fallbacks)
