package com.pantrixapp.raf.core.designsystem.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.foundation.adaptive.FoldOrientation
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowFold
import com.pantrixui.foundation.adaptive.WindowPosture
import com.pantrixui.foundation.adaptive.WindowVerticalBar
import com.pantrixui.foundation.platform.PlatformType

/**
 * The windows the boards are drawn in, for the previews and for the pictures the tests keep, each with the ways of the
 * platform it is of. A folding phone parts its long side in the middle: on a table it is taller than it is wide.
 */
enum class BoardWindow(
    val label: String,
    val fileName: String,
    val size: DpSize,
    val platform: PlatformType = PlatformType.Android,
    private val fold: FoldOrientation? = null
) {
    Phone("Phone", "phone", DpSize(390.dp, 844.dp)),
    PhoneOnItsSide("Phone, on its side", "phone-side", DpSize(844.dp, 390.dp)),

    DuoClosed("iPhone Duo, closed", "duo-closed", DpSize(466.dp, 678.dp), PlatformType.Ios),
    DuoOpen("iPhone Duo, open", "duo-open", DpSize(951.dp, 669.dp), PlatformType.Ios),
    DuoUpright("iPhone Duo, open and upright", "duo-upright", DpSize(669.dp, 951.dp), PlatformType.Ios),
    DuoAsABook(
        "iPhone Duo, held like a book",
        "duo-book",
        DpSize(951.dp, 669.dp),
        PlatformType.Ios,
        FoldOrientation.Vertical
    ),
    DuoOnATable(
        "iPhone Duo, on a table",
        "duo-table",
        DpSize(669.dp, 951.dp),
        PlatformType.Ios,
        FoldOrientation.Horizontal
    ),

    FoldClosed("Xiaomi 18 Fold, closed", "fold-closed", DpSize(445.dp, 652.dp)),
    FoldOpen("Xiaomi 18 Fold, open", "fold-open", DpSize(901.dp, 637.dp)),
    FoldUpright("Xiaomi 18 Fold, open and upright", "fold-upright", DpSize(637.dp, 901.dp)),
    FoldAsABook(
        "Xiaomi 18 Fold, held like a book",
        "fold-book",
        DpSize(901.dp, 637.dp),
        fold = FoldOrientation.Vertical
    ),
    FoldOnATable(
        "Xiaomi 18 Fold, on a table",
        "fold-table",
        DpSize(637.dp, 901.dp),
        fold = FoldOrientation.Horizontal
    ),

    TabletUpright("Tablet, upright", "tablet-upright", DpSize(820.dp, 1180.dp)),
    TabletOnItsSide("Tablet, on its side", "tablet-side", DpSize(1180.dp, 820.dp)),
    Desktop("Desktop", "desktop", DpSize(1440.dp, 900.dp), PlatformType.Desktop),
    Web("Web", "web", DpSize(1440.dp, 900.dp), PlatformType.Web);

    /** The window as Pantrix UI knows one, with its fold where it is held half open. */
    fun window(density: Density): PantrixWindow =
        PantrixWindow(size, posture(density), verticalBar = if (this == DuoClosed) column(density) else null)

    private fun posture(density: Density): WindowPosture {
        if (fold == null) return WindowPosture.Flat
        val (width, height) = with(density) { size.width.toPx() to size.height.toPx() }

        // A fold in one screen has no thickness, and iOS asks for 20 points on each side of it.
        fun strip(half: Float): Rect = when (fold) {
            FoldOrientation.Vertical -> Rect(width / 2 - half, 0f, width / 2 + half, height)
            FoldOrientation.Horizontal -> Rect(0f, height / 2 - half, width, height / 2 + half)
        }
        val clear = if (platform == PlatformType.Ios) with(density) { FoldRoom.toPx() } else 0f
        val half = WindowFold(
            bounds = strip(0f),
            fold,
            isHalfOpened = true,
            isSeparating = true,
            isOccluding = false,
            clearance = strip(clear)
        )
        return WindowPosture(listOf(half))
    }

    /** The column iOS keeps for the app's bars at the end of the iPhone Duo's outer screen, as the board has it. */
    private fun column(density: Density): WindowVerticalBar = with(density) {
        val (width, height) = size.width.toPx() to size.height.toPx()
        val start = width - ColumnWidth.toPx()
        // The screen's round corner takes a part of the column's outer side.
        WindowVerticalBar(
            bounds = Rect(start, 0f, width, height),
            barBounds = Rect(start, ColumnTop.toPx(), width - ColumnCorner.toPx(), height - ColumnFoot.toPx())
        )
    }

    private companion object {
        val ColumnWidth = 83.dp
        val ColumnTop = 104.dp
        val ColumnFoot = 28.dp
        val ColumnCorner = 13.dp
        val FoldRoom = 20.dp
    }
}

@Composable
internal fun BoardWindow.remembered(): PantrixWindow {
    val density = LocalDensity.current
    return remember(this, density) { window(density) }
}

/** Every window of the boards, for a preview that draws a screen in each. */
class BoardWindows : PreviewParameterProvider<BoardWindow> {
    override val values: Sequence<BoardWindow> = BoardWindow.entries.asSequence()

    override fun getDisplayName(index: Int): String = BoardWindow.entries[index].label
}

/**
 * A preview with room for the largest of the [BoardWindow]s: each is drawn as large as it is.
 *
 * ```
 * @WindowPreviews
 * @Composable
 * private fun Windows(@PreviewParameter(BoardWindows::class) window: BoardWindow) =
 *     RafPreview(window) { OrdersScreen(sample) }
 * ```
 */
@Preview(device = "spec:width=1440dp,height=1200dp,dpi=240")
annotation class WindowPreviews

/** A preview of one state on a phone. */
@Preview(widthDp = 390, heightDp = 844)
annotation class PhonePreviews
