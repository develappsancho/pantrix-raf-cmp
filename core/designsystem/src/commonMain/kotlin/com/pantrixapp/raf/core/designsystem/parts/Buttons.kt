package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixui.components.elements.badge.PantrixBadge
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.color.LocalPantrixColors
import com.pantrixui.foundation.token.typography.LocalPantrixTypography
import com.pantrixui.foundation.token.typography.TypeRole

/**
 * The page's main button. While it cannot be pressed it is drawn as it is, faded: the library's own would be grey.
 *
 * @param style What is said of its size, for one that has little room.
 * @param isLoading Whether what it asked for is under way. It is then faded a little, and turns.
 */
@Composable
fun MainButton(
    text: String,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: ButtonStyle? = null,
    isLoading: Boolean = false
) {
    val colors = PantrixTheme.colors
    val faded = colors.copy(
        disabledContainer = colors.primary.color.copy(alpha = FADED).compositeOver(colors.background),
        disabledContent = colors.primary.onColor.copy(alpha = FADED).compositeOver(colors.background)
    )
    CompositionLocalProvider(LocalPantrixColors provides faded) {
        PantrixButton(
            text,
            onClick,
            if (isLoading) modifier.alpha(BUSY) else modifier,
            enabled = enabled,
            loading = isLoading,
            fullWidth = true,
            style = style,
            tagKey = tagKey
        )
    }
}

private const val FADED = 0.45f

/** How much is left of its colours while it is busy. */
private const val BUSY = 0.82f

/**
 * Words that are pressed, beside a title or a count. They take the room of the words alone.
 *
 * @param isQuiet Whether they are written in the ink and not in the shop's green.
 */
@Composable
fun LinkButton(
    text: String,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    isQuiet: Boolean = false
) {
    val ink = if (isQuiet) PantrixTheme.colors.textPrimary else PantrixTheme.colors.primary.color
    val measurer = rememberTextMeasurer()
    val style = type.strongFootnote
    val words = remember(measurer, text, style) { measurer.measure(text, style, maxLines = 1).size.width }
    PantrixButton(
        text,
        onClick,
        modifier.asWideAs(words).laidOutAtHeight(24.dp),
        variant = ButtonVariant.Text,
        size = ButtonSize.Small,
        style = LinkStyle,
        colors = ButtonColors(container = Color.Transparent, content = ink),
        tagKey = tagKey
    )
}

/**
 * Takes the room of the words alone, [width] pixels, where they are shorter than what a finger needs. What is pressed
 * reaches past them at both sides, and a short word still ends where its line does.
 */
private fun Modifier.asWideAs(width: Int): Modifier = layout { measurable, constraints ->
    val control = measurable.measure(constraints)
    val shown = minOf(width, control.width)
    layout(shown, control.height) { control.placeRelative((shown - control.width) / 2, 0) }
}

private val LinkStyle = ButtonStyle(
    small = ButtonSizeStyle(
        height = 28.dp,
        horizontalPadding = 0.dp,
        labelRole = TypeRole.Footnote,
        labelWeight = FontWeight.SemiBold
    )
)

/** The colours of a button that stands beside the page's main one. */
@Composable
fun quietButtonColors(): ButtonColors = ButtonColors(
    container = PantrixTheme.colors.surface,
    content = PantrixTheme.colors.textPrimary,
    border = PantrixTheme.colors.border
)

/**
 * Lays a control out as large as it is drawn. What a finger may press is larger, 48dp at the least, and reaches over
 * what stands beside it: the drawing's gaps stay as they are.
 */
fun Modifier.laidOutAt(size: Dp): Modifier = size(size).wrapContentSize(unbounded = true)

/** [laidOutAt] for a control that is as wide as its words. */
fun Modifier.laidOutAtHeight(height: Dp): Modifier = layout { measurable, constraints ->
    // As high as it is pressed, whatever room the row has.
    val control = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val high = constraints.constrainHeight(height.roundToPx())
    layout(control.width, high) { control.placeRelative(0, (high - control.height) / 2) }
}

/**
 * A square button with an icon, on a ground of its own.
 *
 * @param label What it does, for TalkBack. It says the count too.
 * @param count The number at its corner. None is shown for 0.
 */
@Composable
fun SquareButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    count: Int = 0
) {
    Box(modifier) {
        PantrixIconButton(
            imageVector = icon,
            contentDescription = label,
            onClick = onClick,
            modifier = Modifier.laidOutAt(SquareSize),
            variant = ButtonVariant.Outline,
            shape = PantrixTheme.shapes.md,
            colors = quietButtonColors(),
            tagKey = tagKey
        )
        if (count > 0) CountMark(count, Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp))
    }
}

/** How wide and high a [SquareButton] is. */
val SquareSize: Dp = 44.dp

/** How many there are, in the shop's yellow. What it counts is said by what it stands on. */
@Composable
fun CountMark(count: Int, modifier: Modifier = Modifier) = HeavyCounts {
    PantrixBadge(
        modifier = modifier.clearAndSetSemantics {},
        count = count,
        colors = PantrixTheme.raf.count
    )
}

/**
 * Has the numbers of the counts in [content] drawn as heavy as the boards have them. A badge has no weight of its own
 * to set (Pantrix UI finding 10): it is written in the theme's `caption`. Whatever else in [content] is written in that
 * is given its style by name.
 */
@Composable
fun HeavyCounts(content: @Composable () -> Unit) {
    val typography = PantrixTheme.typography
    val heavy = remember(typography) {
        typography.copy(caption = typography.caption.copy(fontWeight = FontWeight.ExtraBold))
    }
    CompositionLocalProvider(LocalPantrixTypography provides heavy, content = content)
}

/** The square with the way back. */
@Composable
fun BackSquare(onClick: () -> Unit, modifier: Modifier = Modifier) {
    SquareButton(RafIcons.Back, shopWords.current.back, onClick, tagKey = "back", modifier)
}

/** What is told of the stockroom while something is set in it. */
enum class StockroomAlert {
    /** Something only takes time. */
    Slow,

    /** Something goes wrong. */
    Wrong
}

/** What is set in the stockroom, or null where nothing is. */
val LocalStockroomAlert = staticCompositionLocalOf<StockroomAlert?> { null }

/** The way to the stockroom in the column of an iPhone Duo, in a capsule as the places have it there. */
@Composable
fun StockroomCapsule(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = PantrixTheme.shapes.full
    Box(modifier) {
        PantrixIconButton(
            imageVector = RafIcons.Sliders,
            contentDescription = stockroomLabel(),
            onClick = onClick,
            modifier = Modifier
                .background(PantrixTheme.colors.surface, shape)
                .border(1.dp, PantrixTheme.colors.border, shape)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            shape = shape,
            colors = ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textSecondary),
            tagKey = "stockroom"
        )
        // The capsule's edge is round where a square's corner is.
        AlertDot(Modifier.align(Alignment.TopEnd).offset(x = (-3).dp, y = 3.dp))
    }
}

/**
 * The way to the stockroom, on every page that has it. While something is set there a dot is lit on it: whoever holds
 * the phone does not forget it, and who looks on does not notice.
 */
@Composable
fun StockroomButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) {
        SquareButton(RafIcons.Sliders, stockroomLabel(), onClick, tagKey = "stockroom")
        AlertDot(Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp))
    }
}

@Composable
@ReadOnlyComposable
private fun stockroomLabel(): String =
    shopWords.current.run { if (LocalStockroomAlert.current == null) stockroom else stockroomSet }

/** What tells of the stockroom while something is set in it, or nothing. */
@Composable
private fun AlertDot(modifier: Modifier) {
    val alert = LocalStockroomAlert.current ?: return
    Box(
        modifier
            .size(14.dp)
            .background(PantrixTheme.colors.background, CircleShape)
            .wrapContentSize()
            .size(8.dp)
            .background(alert.color, CircleShape)
    )
}

/** The colour of the dot that tells of it. */
val StockroomAlert.color: Color
    @Composable
    @ReadOnlyComposable
    get() = if (this == StockroomAlert.Slow) PantrixTheme.raf.few else PantrixTheme.raf.alarm
