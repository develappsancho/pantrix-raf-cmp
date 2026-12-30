package com.pantrixapp.raf.feature.signin.pages.signin.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow

/** How the page is laid out, by its window alone. */
internal enum class SignInArrangement {
    /** The customers under the question, and the button at the foot of the window. */
    Narrow,

    /**
     * The same as a column in the middle, with the button under the customers: an upright window, and one so wide that
     * two halves would lie far apart.
     */
    Column,

    /** The question beside the customers. */
    Beside,

    /** The question over a fold, the customers under it. */
    Tabletop;

    companion object {
        fun of(window: PantrixWindow): SignInArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.isNarrow -> Narrow
            window.widthClass >= WindowWidthClass.Large -> Column
            window.size.width > window.size.height -> Beside
            else -> Column
        }
    }
}
