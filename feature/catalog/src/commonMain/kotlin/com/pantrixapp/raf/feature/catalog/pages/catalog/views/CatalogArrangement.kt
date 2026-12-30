package com.pantrixapp.raf.feature.catalog.pages.catalog.views

import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort

/** How the list is laid out, by its window alone. */
enum class CatalogArrangement {
    /** Two in a row. A product opens in the list's place. */
    Narrow,

    /** The same with four in a row, on a phone that lies on its side. */
    Short,

    /** Three in a row or more, in an upright window. */
    Upright,

    /** The list, and beside it the product that was chosen. */
    BesideProduct,

    /** The filter, and beside it the list. A product has a page of its own. */
    BesideFilter,

    /** The products over a fold, what orders and filters them under it. */
    Tabletop;

    /** Whether a product stands beside the list, and is no page of its own. */
    val showsProduct: Boolean get() = this == BesideProduct

    companion object {
        fun of(window: PantrixWindow): CatalogArrangement = when {
            window.posture.isTabletop -> Tabletop
            window.isNarrow -> Narrow
            window.isShort -> Short
            window.widthClass >= WindowWidthClass.Large -> BesideFilter
            window.widthClass == WindowWidthClass.Medium -> Upright
            window.size.width > window.size.height -> BesideProduct
            else -> Upright
        }
    }
}
