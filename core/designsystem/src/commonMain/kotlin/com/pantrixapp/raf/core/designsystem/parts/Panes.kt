package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A page with rows, and beside it what a row leads to. In a folding phone held like a book each has a half.
 *
 * @param page The rows. They reach the window's start, and not its end.
 * @param pane What stands at the window's end.
 */
@Composable
fun BesidePane(page: @Composable () -> Unit, pane: @Composable () -> Unit) {
    if (PantrixTheme.window.posture.isBook) {
        PantrixTwoPane(first = page, second = pane, modifier = Modifier.fillMaxSize(), gap = 0.dp)
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // The drawing's 440 are beside the places of the app, which the page's own room has at its start here.
        val start = insideBars().calculateStartPadding(LocalLayoutDirection.current)
        val rows = start + minOf(440.dp, (maxWidth - start) * SHARE)
        Row {
            Box(Modifier.width(rows)) { page() }
            PantrixVerticalDivider(Modifier.fillMaxHeight())
            Box(Modifier.weight(1f)) { pane() }
        }
    }
}

/** How much of a window that is hardly wide enough for both the rows have. */
private const val SHARE = 0.48f
