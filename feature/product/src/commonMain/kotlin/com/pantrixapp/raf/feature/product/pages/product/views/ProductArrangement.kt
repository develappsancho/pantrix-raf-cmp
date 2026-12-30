package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow

/** How the page is laid out, by its window alone. */
internal enum class ProductArrangement {
    /** The picture reaches the top of the window, and the words stand under it. */
    Narrow,

    /** The same with the picture as a card: a folding phone's outer screen, and a window taller than it is wide. */
    Card,

    /** The picture beside the words, each on its side of a fold where one parts them. */
    Beside,

    /** The picture beside the words and what was written about the product. */
    Wide,

    /** The picture over a fold, the words under it. */
    Tabletop,

    /** The picture as a card over the words, beside the list the product was chosen from. */
    Pane;

    companion object {
        fun of(window: PantrixWindow, isBesideList: Boolean = false): ProductArrangement = when {
            isBesideList -> Pane
            window.posture.isTabletop -> Tabletop
            window.posture.isBook -> Beside
            window.isNarrow -> if (window.hasColumn || window.size.height < LowBelow) Card else Narrow
            window.widthClass == WindowWidthClass.Medium -> Card
            window.size.height > window.size.width -> Card
            window.widthClass >= WindowWidthClass.Large -> Wide
            else -> Beside
        }

        private val LowBelow = 700.dp
    }
}
