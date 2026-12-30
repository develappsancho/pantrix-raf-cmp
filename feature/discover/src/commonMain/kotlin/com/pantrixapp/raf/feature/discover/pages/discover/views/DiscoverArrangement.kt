package com.pantrixapp.raf.feature.discover.pages.discover.views

import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.feature.discover.pages.discover.views.components.WeeklyShelfLayout
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isShort

/** How the page is laid out, by its window alone. */
internal sealed interface DiscoverArrangement {
    /**
     * The logo, the search field, and the shelf under its title.
     *
     * @property isLow Whether the window is lower than a phone, as a folding phone's outer screen is: the gaps are
     *   smaller.
     */
    data class Narrow(val isLow: Boolean) : DiscoverArrangement

    /** A short window: a title with its buttons, and one row. */
    data object Short : DiscoverArrangement

    /** The title over the search field, and a tall shelf. */
    data object Upright : DiscoverArrangement

    /** The title beside the search field, over a wide shelf. */
    data class Spread(val layout: WeeklyShelfLayout) : DiscoverArrangement

    /** Two halves beside a fold. */
    data object Book : DiscoverArrangement

    /** The shelf over a fold, and what is touched under it. */
    data object Tabletop : DiscoverArrangement

    companion object {
        fun of(window: PantrixWindow): DiscoverArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.posture.isBook -> Book
            window.widthClass == WindowWidthClass.Compact -> Narrow(isLow = window.size.height < LowBelow)
            window.isShort -> Short
            window.widthClass == WindowWidthClass.Medium || window.size.height > window.size.width -> Upright
            window.widthClass >= WindowWidthClass.Large -> Spread(WeeklyShelfLayout.Widest)
            else -> Spread(WeeklyShelfLayout.Wide)
        }

        private val LowBelow = 700.dp
    }
}
