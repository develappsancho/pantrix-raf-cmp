package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * One of a few things to choose from, in a card of its own.
 *
 * @param title What it is.
 * @param words What is said of it.
 * @param isChosen Whether it is the one.
 * @param height How high it is at the least.
 * @param leading What stands before the words.
 */
@Composable
fun ChoiceRow(
    title: String,
    words: String,
    isChosen: Boolean,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    height: Dp = 80.dp,
    leading: @Composable () -> Unit
) {
    val line = if (isChosen) PantrixTheme.colors.primary.color else PantrixTheme.colors.border
    PantrixCard(
        modifier = modifier
            .fillMaxWidth()
            .border(if (isChosen) 2.dp else 1.dp, line, PantrixTheme.shapes.xl)
            .semantics {
                selected = isChosen
                role = Role.RadioButton
            },
        variant = CardVariant.Filled,
        onClick = onClick,
        colors = CardColors(container = PantrixTheme.colors.surface),
        contentPadding = PaddingValues(horizontal = PantrixTheme.spacing.lg),
        contentDescription = "$title, $words",
        tagKey = tagKey
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = height).padding(vertical = PantrixTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            // The card says the two already: Pantrix UI finding 11.
            Column(Modifier.weight(1f).clearAndSetSemantics {}) {
                PantrixText(title, style = type.strongBody)
                PantrixText(words, style = type.footnote, color = PantrixTheme.colors.textSecondary)
            }
            ChoiceMark(isChosen)
        }
    }
}

/** The mark at the end of one of a few things to choose from. */
@Composable
fun ChoiceMark(isChosen: Boolean, modifier: Modifier = Modifier) {
    val primary = PantrixTheme.colors.primary
    val round = if (isChosen) {
        Modifier.background(primary.color, CircleShape)
    } else {
        Modifier.border(2.dp, PantrixTheme.colors.border, CircleShape)
    }
    Box(modifier.size(24.dp).then(round), contentAlignment = Alignment.Center) {
        if (isChosen) PantrixIcon(RafIcons.Check, contentDescription = null, size = 14.dp, tint = primary.onColor)
    }
}

/** A card as it looks in a wallet. */
@Composable
fun CardFace(tone: BayTone, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(56.dp, 38.dp)
            .background(PantrixTheme.raf[tone], RoundedCornerShape(9.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Box(Modifier.size(14.dp, 10.dp).background(PantrixTheme.raf.onBay, RoundedCornerShape(3.dp)))
    }
}
