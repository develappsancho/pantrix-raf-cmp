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
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.skeleton.PantrixSkeleton
import com.pantrixui.components.elements.skeleton.SkeletonColors
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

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

/** A name, and what it is, at the two ends of a row of a [ListCard]. */
@Composable
fun NamedRow(name: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = PantrixTheme.spacing.lg, vertical = PantrixTheme.spacing.xs)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(name, Modifier.weight(1f), style = type.body, color = PantrixTheme.colors.textSecondary)
        PantrixText(value, style = type.strongBody)
    }
}

/** An icon on a square ground, at the start of a row. */
@Composable
fun IconSquare(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier.size(36.dp).background(PantrixTheme.colors.neutral.container, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center
    ) {
        PantrixIcon(icon, contentDescription = null, size = 20.dp, tint = PantrixTheme.colors.textPrimary)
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

/** What says that a row leads somewhere, at its end. The library's own is as pale as what is said of the row. */
@Composable
fun RowArrow() {
    PantrixIcon(RafIcons.Forward, contentDescription = null, size = 18.dp, tint = PantrixTheme.colors.textPrimary)
}
