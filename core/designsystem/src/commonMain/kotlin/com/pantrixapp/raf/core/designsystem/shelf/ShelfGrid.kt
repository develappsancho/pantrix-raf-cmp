package com.pantrixapp.raf.core.designsystem.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.color.LocalPantrixColors
import kotlin.math.roundToInt

/** Where a bay is on the shelf: the first column and row it takes, and how many of them. */
data class ShelfSpot(val column: Int, val row: Int, val columns: Int = 1, val rows: Int = 1)

/** Puts a bay where it belongs on its [Shelf]. */
fun Modifier.shelfSpot(spot: ShelfSpot): Modifier = layoutId(spot)

/**
 * The wood that holds the bays: columns that share the width by their weight, and rows that share the height. Pantrix
 * UI has no such part, so Raf builds it.
 *
 * @param columnWeights The columns, and how wide each is beside the others.
 * @param rowWeights The rows, and how high each is beside the others.
 * @param bays What stands on it, each at its [shelfSpot].
 */
@Composable
fun Shelf(
    columnWeights: List<Float>,
    rowWeights: List<Float>,
    modifier: Modifier = Modifier,
    bays: @Composable () -> Unit
) {
    // The theme's green is as dark as the wood: round a bay the keyboard's mark is in the shop's yellow.
    val colors = PantrixTheme.colors.copy(focusRing = PantrixTheme.raf.mark)
    Layout(
        content = { CompositionLocalProvider(LocalPantrixColors provides colors, content = bays) },
        modifier = modifier
            .background(PantrixTheme.raf.wood, RoundedCornerShape(ShelfMeasures.Corner))
            .padding(ShelfMeasures.Board)
    ) { measurables, constraints ->
        val gap = ShelfMeasures.Board.roundToPx()
        val natural = (NaturalRow.toPx() * rowWeights.sum()).roundToInt() + gap * (rowWeights.size - 1)
        val size = IntSize(
            width = constraints.maxWidth,
            height = if (constraints.hasBoundedHeight) constraints.maxHeight else natural
        )
        val placed = measurables.map { measurable ->
            val frame = shelfFrame(measurable.layoutId as ShelfSpot, size, columnWeights, rowWeights, gap)
            measurable.measure(Constraints.fixed(frame.width, frame.height)) to frame.topLeft
        }
        layout(size.width, size.height) { placed.forEach { (bay, place) -> bay.placeRelative(place) } }
    }
}

/** The same with [columns] columns of one width. */
@Composable
fun Shelf(columns: Int, rowWeights: List<Float>, modifier: Modifier = Modifier, bays: @Composable () -> Unit) =
    Shelf(List(columns) { 1f }, rowWeights, modifier, bays)

/** The room of a spot on a shelf of some size, counted from the start of a line. */
internal fun shelfFrame(
    spot: ShelfSpot,
    size: IntSize,
    columnWeights: List<Float>,
    rowWeights: List<Float>,
    gap: Int
): IntRect {
    val column = (size.width - gap * (columnWeights.size - 1)) / columnWeights.sum()
    val unit = (size.height - gap * (rowWeights.size - 1)) / rowWeights.sum()

    // An edge is rounded where it lies, so that two bays beside one another keep the wood between them even.
    fun across(index: Int): Float {
        val widths = columnWeights.take(index).sum()
        return (column + gap) * widths + gap * (index - widths)
    }

    fun down(index: Int): Float = rowWeights.take(index).sum() * unit + gap * index
    return IntRect(
        left = across(spot.column).roundToInt(),
        top = down(spot.row).roundToInt(),
        right = across(spot.column + spot.columns).roundToInt() - gap,
        bottom = down(spot.row + spot.rows).roundToInt() - gap
    )
}

/** How thick the wood is, and how round. */
internal object ShelfMeasures {
    val Board = 10.dp
    val Corner = 24.dp

    /** The room a bay's name and price take at its top. */
    val Label = 52.dp
}

/** The height of a row whose weight is one, where no height is given. */
private val NaturalRow = 160.dp
