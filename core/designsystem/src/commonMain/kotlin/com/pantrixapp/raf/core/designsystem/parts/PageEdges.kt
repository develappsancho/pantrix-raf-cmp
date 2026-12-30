package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the window gives a page. It is read once, over the page's panes: inside one the window is the pane.
 *
 * @property margin The room at its sides.
 * @property end The room at its end, which is less beside the column of an iPhone Duo.
 * @property top The room over its title.
 * @property hasStockroom Whether the way to the stockroom stands beside the title. A wider window has it among its
 *   places, and so has that column.
 */
class PageEdges(val margin: Dp, val end: Dp, val top: Dp, val isShort: Boolean, val hasStockroom: Boolean) {
    /** The margin of a page that has something beside it: no wider than the drawing has it. */
    val marginBesidePane: Dp get() = minOf(margin, 28.dp)
}

@Composable
fun pageEdges(): PageEdges {
    val window = PantrixTheme.window
    val margin = PantrixTheme.layout.margin
    return PageEdges(
        margin = margin,
        end = if (window.isNarrow) narrowEnd() else margin,
        top = when {
            window.hasColumn -> PantrixTheme.spacing.xl
            window.isNarrow -> PantrixTheme.spacing.xs
            window.isShort -> 18.dp
            else -> margin
        },
        isShort = window.isShort,
        hasStockroom = window.isNarrow && !window.hasColumn
    )
}
