package com.pantrixapp.raf.feature.account.pages.consent.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow

/**
 * How the question is laid out, by its window alone. The boards draw it on a phone; in the other windows it goes the
 * way of the page to sign in on, which comes after it.
 */
internal enum class ConsentArrangement {
    /** The shelf over the question, and the answers at the foot of the window. */
    Narrow,

    /** The same as a column in the middle, with the answers under the words. */
    Column,

    /** The shelf beside the question. */
    Beside,

    /** The shelf over a fold, the question under it. */
    Tabletop;

    companion object {
        fun of(window: PantrixWindow): ConsentArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.isNarrow -> Narrow
            window.widthClass >= WindowWidthClass.Large -> Column
            window.size.width > window.size.height -> Beside
            else -> Column
        }
    }
}
