package com.pantrixapp.raf.feature.search.pages.search.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.isNarrow

/** How the page is laid out, by its window alone. */
internal enum class SearchArrangement {
    /** One thing under the other. */
    Narrow,

    /** What was looked for beside the shelves. */
    Wide,

    /** The field and what it finds in one half, the shelves in the other. */
    Book,

    /** The field and what it finds over the fold, the shelves under it. */
    Tabletop;

    companion object {
        fun of(window: PantrixWindow): SearchArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.posture.isBook -> Book
            window.isNarrow -> Narrow
            else -> Wide
        }
    }
}
