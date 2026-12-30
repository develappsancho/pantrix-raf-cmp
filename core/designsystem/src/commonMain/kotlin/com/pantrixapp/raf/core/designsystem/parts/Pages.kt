package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixui.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A page as high as its room, whose last part takes the height the others leave. Where that would be less than [least]
 * the page is higher than its room, and scrolls.
 *
 * @param least The least height of the last part.
 * @param spacing The gap between two parts.
 * @param contentPadding The room round the parts, which scrolls with them.
 */
@Composable
fun FillingPage(
    least: Dp,
    spacing: Dp,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val room = maxHeight - contentPadding.calculateTopPadding() - contentPadding.calculateBottomPadding()
        Layout(
            content = content,
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(contentPadding)
        ) { measurables, constraints ->
            val gap = spacing.roundToPx()
            val loose = Constraints(minWidth = constraints.maxWidth, maxWidth = constraints.maxWidth)
            val fixed = measurables.dropLast(1).map { it.measure(loose) }
            val taken = fixed.sumOf { it.height + gap }
            val left = maxOf(room.roundToPx() - taken, least.roundToPx())
            val parts = fixed + measurables.takeLast(1).map {
                it.measure(loose.copy(minHeight = left, maxHeight = left))
            }
            layout(constraints.maxWidth, taken + left) {
                var top = 0
                parts.forEach { part ->
                    part.placeRelative(0, top)
                    top += part.height + gap
                }
            }
        }
    }
}

/**
 * The room round a page's content, with that of the app's bars and of the system's added at each edge.
 *
 * @param horizontal The page's own room at its sides. [start] and [end] say it for each.
 * @param reachesTop Whether the content is the one that lies under the bar at the top.
 * @param reachesBottom Whether it is the one that lies over the bar at the bottom.
 * @param reachesStart Whether it reaches the window's start, and not only a pane beside it.
 * @param reachesEnd The same for the window's end.
 */
@Composable
fun insideBars(
    horizontal: Dp = 0.dp,
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
    reachesTop: Boolean = true,
    reachesBottom: Boolean = true,
    reachesStart: Boolean = true,
    reachesEnd: Boolean = true,
    start: Dp = horizontal,
    end: Dp = horizontal
): PaddingValues {
    val bars = LocalPantrixScaffoldPadding.current
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = start + if (reachesStart) bars.calculateStartPadding(direction) else 0.dp,
        top = top + if (reachesTop) bars.calculateTopPadding() else 0.dp,
        end = end + if (reachesEnd) bars.calculateEndPadding(direction) else 0.dp,
        bottom = bottom + if (reachesBottom) bars.calculateBottomPadding() else 0.dp
    )
}

/**
 * Whether the places of the app, and the stockroom, stand in the column that iOS keeps at the end of an iPhone Duo's
 * outer screen. A page then has no buttons for them, and stands nearer to that side.
 */
val PantrixWindow.hasColumn: Boolean get() = verticalBar != null && isNarrow

/** The room of a narrow page at its end. */
@Composable
@ReadOnlyComposable
fun narrowEnd(): Dp = if (PantrixTheme.window.hasColumn) PantrixTheme.spacing.sm else PantrixTheme.layout.margin

/**
 * The room under what stands last on a narrow page, over that of the bars. Beside the column of an iPhone Duo the two
 * end at one height.
 *
 * @param otherwise The room where there is no such column, and over the keyboard.
 */
@Composable
fun narrowFoot(otherwise: Dp): Dp {
    val window = PantrixTheme.window
    val column = window.verticalBar?.takeIf { window.hasColumn } ?: return otherwise
    // Over the keyboard there is no column to end with.
    if (WindowInsets.ime.getBottom(LocalDensity.current) > 0) return otherwise
    val foot = window.size.height - with(LocalDensity.current) { column.barBounds.bottom.toDp() }
    return (foot - LocalPantrixScaffoldPadding.current.calculateBottomPadding()).coerceAtLeast(0.dp)
}

/**
 * How far a page keeps from the fold of a phone held like a book, beside what Pantrix UI leaves free by itself: iOS
 * asks for a strip round the fold, and Android for none. On each phone it comes to 32.
 */
@Composable
fun roomBesideFold(): Dp {
    val fold = PantrixTheme.window.posture.folds.firstOrNull() ?: return 0.dp
    val left = with(LocalDensity.current) { fold.clearance.width.toDp() / 2 }
    return (FoldRoom - left).coerceAtLeast(0.dp)
}

private val FoldRoom = 32.dp

/** As wide as its room and a little more at each side, which takes no room. A mark round what is in it has it. */
fun Modifier.widerBy(more: Dp): Modifier = layout { measurable, constraints ->
    val out = more.roundToPx()
    val row = measurable.measure(constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth + out * 2))
    layout(constraints.maxWidth, row.height) { row.place(-out, 0) }
}

/**
 * Keeps a page with fields over the keyboard. The page has the room of the app's bars in it already, which the keyboard
 * covers: it is not taken twice.
 */
@Composable
fun Modifier.overKeyboard(): Modifier =
    consumeWindowInsets(LocalPantrixScaffoldPadding.current).imePadding()

/**
 * A page's title, with the way back before it. It stands in the middle, or right after the way back.
 *
 * @param onBack Called to go back, or null where there is no way back.
 * @param isLeading Whether the title stands at the start, where a page has little room.
 * @param trailing What stands at the end: as wide as the way back, so that the title stays in the middle.
 */
@Composable
fun PageHead(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    isLeading: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SquareSize)
            .padding(vertical = PantrixTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            onBack != null -> BackSquare(onBack)
            !isLeading -> Box(Modifier.size(SquareSize))
        }
        PantrixText(
            title,
            Modifier.weight(1f),
            style = type.subtitle,
            textAlign = if (isLeading) TextAlign.Start else TextAlign.Center,
            maxLines = 1,
            role = TextRole.Heading(level = 1)
        )
        when {
            trailing != null -> trailing()
            !isLeading -> Box(Modifier.size(SquareSize, 0.dp))
        }
    }
}
