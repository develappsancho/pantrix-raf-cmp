package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.chip.ChipColors
import com.pantrixui.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.components.elements.switchbutton.SwitchColors
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.a11y.rememberFocusRingVisible
import com.pantrixui.foundation.testing.LocalTestScope
import com.pantrixui.foundation.testing.pantrixTestTag
import com.pantrixui.foundation.testing.pantrixTestTagOf
import com.pantrixui.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/** The colours of a chip on the shop's ground: white, and in the ink where it is on. */
@Composable
fun chipColors(): ChipColors {
    val ink = PantrixTheme.colors.textPrimary
    val paper = PantrixTheme.colors.background
    return ChipColors(
        container = PantrixTheme.colors.surface,
        content = ink,
        icon = ink,
        border = PantrixTheme.colors.border,
        selectedContainer = ink,
        selectedContent = paper,
        selectedBorder = ink
    )
}

/** [chipColors] for a chip that is always on: it says what holds, and a press changes or removes it. */
@Composable
fun filledChipColors(): ChipColors {
    val ink = PantrixTheme.colors.textPrimary
    val paper = PantrixTheme.colors.background
    return ChipColors(container = ink, content = paper, icon = paper, border = ink)
}

/**
 * A switch as the shop draws it, at the end of a row. One that is off is as quiet as an empty bay.
 *
 * @param label What it turns on, for a screen reader.
 */
@Composable
fun RafSwitch(isOn: Boolean, onChange: (Boolean) -> Unit, label: String, tagKey: String) = PantrixSwitchButton(
    checked = isOn,
    onCheckedChange = onChange,
    // The library keeps this much round it for its mark of a press.
    modifier = Modifier.offset(x = PantrixTheme.spacing.xs),
    colors = SwitchColors(
        checkedThumb = PantrixTheme.colors.primary.onColor,
        uncheckedTrack = PantrixTheme.colors.neutral.container,
        uncheckedThumb = PantrixTheme.colors.textSecondary
    ),
    contentDescription = label,
    tagKey = tagKey
)

/**
 * Something that is on or off, with its switch at the end, level with the middle of its words. The library's own label
 * has it level with the first line.
 *
 * @param words What is said of it, or null where its name says it all.
 */
@Composable
fun SwitchLine(
    title: String,
    words: String?,
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier
) {
    val now by rememberUpdatedState(isOn)
    val tell by rememberUpdatedState(onChange)
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier
                .weight(1f)
                // The words are pressed as the switch is, and a screen reader reads them on it.
                .pointerInput(Unit) { detectTapGestures { tell(!now) } }
                .clearAndSetSemantics {}
        ) {
            PantrixText(title, style = type.strongBody)
            if (words != null) {
                PantrixText(words, style = type.footnote, color = PantrixTheme.colors.textSecondary)
            }
        }
        RafSwitch(isOn, onChange, listOfNotNull(title, words).joinToString(), tagKey)
    }
}

/**
 * One of a few things to choose from, as a line of a sheet.
 *
 * @param words What is said of it, or null where its name says it all.
 * @param height How high the line is: the same for each of a sheet's.
 */
@Composable
fun ChoiceLine(
    title: String,
    isChosen: Boolean,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    words: String? = null,
    height: Dp = 52.dp
) {
    PantrixListItem(
        headline = title,
        // What is pressed, and the keyboard's mark, reach a little past the words.
        modifier = modifier.widerBy(PantrixTheme.spacing.sm).semantics {
            selected = isChosen
            role = Role.RadioButton
        },
        supportingText = words,
        trailing = { ChoiceMark(isChosen) },
        onClick = onClick,
        style = ListItemStyle(
            horizontalPadding = PantrixTheme.spacing.sm,
            medium = ListItemSizeStyle(oneLineHeight = height, twoLineHeight = height)
        ),
        headlineStyle = type.callout.copy(fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal),
        supportingTextStyle = type.footnote,
        tagKey = tagKey
    )
}

/**
 * A number between two ends, set by a drag along a line. Pantrix UI has no such control, so Raf builds it.
 *
 * @param range Its two ends.
 * @param label What the number is, for a screen reader.
 * @param words The number as a screen reader says it.
 */
@Composable
fun StepSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    words: String,
    tagKey: String,
    modifier: Modifier = Modifier
) {
    val now by rememberUpdatedState(value)
    val tell by rememberUpdatedState(onValueChange)
    val isFromRight = LocalLayoutDirection.current == LayoutDirection.Rtl
    val source = remember { MutableInteractionSource() }

    fun set(next: Int) = next.coerceIn(range).let { if (it != now) tell(it) }
    val colours = SliderColours(
        way = PantrixTheme.colors.neutral.container,
        done = PantrixTheme.colors.primary.color,
        thumb = PantrixTheme.colors.surface,
        // The keyboard moves the thumb: its mark goes round that alone.
        ring = if (rememberFocusRingVisible(source)) PantrixTheme.colors.focusRing else Color.Transparent
    )
    Spacer(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            // At its ends the thumb is as near the edge as the system's way back is.
            .withoutSystemGestures()
            .pantrixTestTag(pantrixTestTagOf("Slider", tagKey, LocalTestScope.current))
            .semantics {
                contentDescription = label
                stateDescription = words
                progressBarRangeInfo =
                    ProgressBarRangeInfo(value.toFloat(), range.first.toFloat()..range.last.toFloat())
                setProgress { asked ->
                    set(asked.roundToInt())
                    true
                }
            }
            .onKeyEvent { event ->
                val step = if (isFromRight) -1 else 1
                val next = when (event.key) {
                    Key.DirectionRight -> now + step
                    Key.DirectionLeft -> now - step
                    Key.DirectionUp -> now + 1
                    Key.DirectionDown -> now - 1
                    Key.MoveHome -> range.first
                    Key.MoveEnd -> range.last
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) set(next)
                true
            }
            .focusable(interactionSource = source)
            .pointerInput(range, isFromRight) {
                val thumb = Thumb.toPx()
                detectHorizontalDragGestures { change, _ ->
                    set(range.at(change.position.x, size.width.toFloat(), thumb, isFromRight))
                }
            }
            .pointerInput(range, isFromRight) {
                val thumb = Thumb.toPx()
                detectTapGestures { set(range.at(it.x, size.width.toFloat(), thumb, isFromRight)) }
            }
            .drawBehind {
                val share = (value - range.first).toFloat() / maxOf(1, range.last - range.first)
                drawSlider(share, colours, isFromRight)
            }
    )
}

/** The number at a place along the line, whose ends are half a thumb in. */
internal fun IntRange.at(x: Float, width: Float, thumb: Float, isFromRight: Boolean): Int {
    val share = ((x - thumb / 2) / maxOf(1f, width - thumb)).coerceIn(0f, 1f)
    val along = if (isFromRight) 1 - share else share
    return first + (along * (last - first)).roundToInt()
}

private class SliderColours(val way: Color, val done: Color, val thumb: Color, val ring: Color)

private fun DrawScope.drawSlider(share: Float, colours: SliderColours, isFromRight: Boolean) {
    val thumb = Thumb.toPx()
    val line = 6.dp.toPx()
    val round = CornerRadius(line / 2)
    val top = (size.height - line) / 2
    val along = thumb / 2 + (size.width - thumb) * share
    val centre = Offset(if (isFromRight) size.width - along else along, size.height / 2)
    drawRoundRect(colours.way, Offset(0f, top), Size(size.width, line), round)
    drawRoundRect(colours.done, Offset(if (isFromRight) centre.x else 0f, top), Size(along, line), round)
    val edge = 3.dp.toPx()
    drawCircle(colours.thumb, thumb / 2, centre)
    drawCircle(colours.done, (thumb - edge) / 2, centre, style = Stroke(edge))
    // As far from the thumb as it is wide.
    drawCircle(colours.ring, (thumb + edge * 3) / 2, centre, style = Stroke(edge))
}

private val Thumb = 28.dp
