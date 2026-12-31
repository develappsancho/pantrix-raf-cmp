package com.pantrixapp.raf.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.pantrixapp.raf.domain.BayTone
import com.pantrixui.components.elements.badge.BadgeColors
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * Every colour of Raf's palette. A screen reads the theme's roles, and from here only what no role stands for: the wood
 * of the shelf, the bays' tones and the marks.
 */
@Immutable
data class RafColors(val isDark: Boolean) {
    /** The wood a shelf is made of. */
    val wood: Color get() = pick(0xFF0B3B2B, 0xFF1F4A38)

    /** The yellow of a count, in the light and in the dark. */
    val mark: Color get() = Color(0xFFFFD34D)
    val onMark: Color get() = Color(0xFF0B1712)

    /** A star that is given. */
    val star: Color get() = Color(0xFFE0A400)

    /** The dot beside a stock that is running out, and of something that is set to take its time. */
    val few: Color get() = Color(0xFFE08A00)

    /** The dot of something that is set to go wrong. */
    val alarm: Color get() = Color(0xFFD8382C)

    /** The lamps of the stockroom, which is always dark: what is well, what only takes time, what goes wrong, off. */
    val lampWell: Color get() = Color(0xFF3ECF8E)
    val lampSlow: Color get() = Color(0xFFFFB020)
    val lampWrong: Color get() = Color(0xFFFF6A5C)
    val lampOff: Color get() = Color(0xFF46554D)

    /** The green of Android's robot. */
    val android: Color get() = Color(0xFF3DDC84)

    /** What is written on a bay. Its tones are light in the dark theme too. */
    val onBay: Color get() = Color(0xFF0B1712)

    /** A text of several lines, a little softer than a title. */
    val reading: Color get() = pick(0xFF2F3D36, 0xFFCDD6D0)

    internal val ground get() = pick(0xFFF4F6F3, 0xFF0A0F0D)
    internal val card get() = pick(0xFFFFFFFF, 0xFF131A17)
    internal val sunk get() = pick(0xFFE8ECE6, 0xFF1C2521)
    internal val ink get() = pick(0xFF0B1712, 0xFFEFF4F0)
    internal val muted get() = pick(0xFF56635C, 0xFF98A69E)

    /** What cannot be pressed for now. */
    internal val faded get() = pick(0xFFA9B3AD, 0xFF55615B)
    internal val line get() = pick(0xFFDCE2DA, 0xFF25302B)
    internal val pine get() = pick(0xFF0B5A3F, 0xFF8FE3B8)
    internal val onPine get() = pick(0xFFFFFFFF, 0xFF06150E)
    internal val positive get() = pick(0xFF0B6B48, 0xFF6FD9A5)
    internal val positiveSoft get() = pick(0xFFE0F3E9, 0xFF11291F)
    internal val negative get() = pick(0xFFB3261E, 0xFFFF8A7E)
    internal val onNegative get() = pick(0xFFFFFFFF, 0xFF2A0B07)
    internal val negativeSoft get() = pick(0xFFFDEAE7, 0xFF351814)
    internal val warning get() = pick(0xFF8A5200, 0xFFFFBE5C)
    internal val onWarning get() = pick(0xFFFFFFFF, 0xFF0B1712)
    internal val warningSoft get() = pick(0xFFFFF0D6, 0xFF33260D)

    /** The colour of a bay. */
    operator fun get(tone: BayTone): Color = when (tone) {
        BayTone.Sage -> pick(0xFFCFE3C6, 0xFFA9C79D)
        BayTone.Sky -> pick(0xFFC6DEF0, 0xFF9DC0D8)
        BayTone.Butter -> pick(0xFFFBE08A, 0xFFE3C464)
        BayTone.Coral -> pick(0xFFFFC2AD, 0xFFEAA28A)
        BayTone.Lilac -> pick(0xFFD9D0F3, 0xFFB9ADD9)
    }

    /** The colours of a count, for a bar that draws its own. */
    val count: BadgeColors get() = BadgeColors(container = mark, content = onMark)

    private fun pick(light: Long, dark: Long): Color = Color(if (isDark) dark else light)
}

/** Raf's own colours, as light or as dark as the theme. */
val PantrixTheme.raf: RafColors
    @Composable
    @ReadOnlyComposable
    get() = RafColors(isDark = colors.background.luminance() < DARK_BELOW)

private const val DARK_BELOW = 0.5f
