package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixui.components.container.alert.AlertColors
import com.pantrixui.components.container.alert.AlertStyle
import com.pantrixui.components.container.alert.AlertTone
import com.pantrixui.components.container.alert.PantrixAlert
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.components.elements.skeleton.SkeletonColors
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeSpec

/** Rows on a ground of their own. */
@Composable
fun ListCard(modifier: Modifier = Modifier, rows: @Composable ColumnScope.() -> Unit) {
    PantrixCard(
        modifier = modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        colors = CardColors(container = PantrixTheme.colors.surface, border = PantrixTheme.colors.border),
        contentPadding = PaddingValues()
    ) {
        // A card parts what it holds, and rows lie one on another.
        Column(content = rows)
    }
}

/**
 * A name, and what it is, at the two ends of a line.
 *
 * @param isCode Whether the value is a number to be read letter by letter.
 */
@Composable
fun NamedValue(name: String, value: String, modifier: Modifier = Modifier, isCode: Boolean = false) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(name, Modifier.weight(1f), style = type.body, color = PantrixTheme.colors.textSecondary)
        PantrixText(value, style = if (isCode) type.code.copy(fontSize = 14.sp) else type.strongBody)
    }
}

/**
 * [NamedValue] as a row of a [ListCard].
 *
 * @param height How high it is at the least. A long list has lower ones.
 */
@Composable
fun NamedRow(
    name: String,
    value: String,
    modifier: Modifier = Modifier,
    isCode: Boolean = false,
    height: Dp = 56.dp
) {
    NamedValue(
        name,
        value,
        modifier
            .heightIn(min = height)
            .padding(horizontal = PantrixTheme.spacing.lg, vertical = PantrixTheme.spacing.xs),
        isCode
    )
}

/** Something worth knowing about the page, said quietly. */
@Composable
fun NoteCard(title: String, words: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .background(PantrixTheme.colors.neutral.container, RoundedCornerShape(18.dp))
            .padding(horizontal = PantrixTheme.spacing.lg, vertical = 14.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixIcon(icon, contentDescription = null, size = 22.dp, tint = PantrixTheme.colors.textPrimary)
        Column(Modifier.weight(1f)) {
            PantrixText(title, style = type.strongBody)
            PantrixText(words, style = type.footnote, color = PantrixTheme.colors.textSecondary)
        }
    }
}

/**
 * Something that has changed or gone wrong, and that the person can go on from. It is read out as it appears.
 *
 * @param tone Whether it is bad news, or good.
 */
@Composable
fun WarningCard(
    title: String,
    words: String,
    icon: ImageVector,
    tagKey: String,
    modifier: Modifier = Modifier,
    tone: AlertTone = AlertTone.Warning
) {
    val name = type.strongBody.toSpanStyle().copy(color = PantrixTheme.colors.textPrimary)
    // The library's own title is as small as the words under it.
    val message = buildAnnotatedString {
        withStyle(name) { append(title) }
        append("\n")
        append(words)
    }
    PantrixAlert(
        message = message,
        modifier = modifier,
        tone = tone,
        icon = icon,
        style = WarningStyle,
        colors = AlertColors(
            content = PantrixTheme.raf.reading,
            accent = when (tone) {
                AlertTone.Danger -> PantrixTheme.colors.danger
                AlertTone.Success -> PantrixTheme.colors.success
                else -> PantrixTheme.colors.warning
            }.color
        ),
        textStyle = type.footnote.copy(lineHeight = 19.sp),
        tagKey = tagKey
    )
}

private val WarningStyle = AlertStyle(
    shape = ShapeSpec.Fixed(RoundedCornerShape(18.dp)),
    contentGap = 12.dp,
    horizontalPadding = 16.dp,
    verticalPadding = 14.dp,
    iconSize = IconSizeSpec.Fixed(22.dp)
)

/** What says that a row leads somewhere, at its end. The library's own is as pale as what is said of the row. */
@Composable
fun RowArrow() {
    PantrixIcon(RafIcons.Forward, contentDescription = null, size = 18.dp, tint = PantrixTheme.colors.textPrimary)
}

/**
 * An icon on a square ground, at the start of a row.
 *
 * @param isLarge Whether it stands in a row of its own, as a choice does.
 */
@Composable
fun IconSquare(icon: ImageVector, modifier: Modifier = Modifier, isLarge: Boolean = false) {
    Box(
        modifier
            .size(if (isLarge) 44.dp else 36.dp)
            .background(PantrixTheme.colors.neutral.container, RoundedCornerShape(if (isLarge) 14.dp else 11.dp)),
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(
            icon,
            contentDescription = null,
            size = if (isLarge) 22.dp else 20.dp,
            tint = PantrixTheme.colors.textPrimary
        )
    }
}

/**
 * Stands in a word's or a button's place while it is on its way, as quiet as an empty bay. What is on its way is said
 * once, by the page.
 */
@Composable
fun WaitingBar(modifier: Modifier = Modifier, shape: Shape = PantrixTheme.shapes.xs) {
    PantrixSkeleton(
        modifier = modifier,
        shape = shape,
        colors = SkeletonColors(
            base = PantrixTheme.colors.neutral.container,
            highlight = PantrixTheme.colors.background
        ),
        contentDescription = null
    )
}
