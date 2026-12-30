package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.Customer
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A customer's initials on a square of their colour. What it says is said by the name beside it.
 *
 * @param size How large the square is.
 * @param isInked Whether it is black, on a ground that has a colour of its own.
 */
@Composable
fun CustomerMark(customer: Customer, modifier: Modifier = Modifier, size: Dp = 44.dp, isInked: Boolean = false) {
    val ink = PantrixTheme.raf.onBay
    Box(
        modifier
            .size(size)
            .background(if (isInked) ink else PantrixTheme.raf[customer.tone], RoundedCornerShape(size * CORNER))
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center
    ) {
        PantrixText(
            customer.initials,
            style = when {
                size > 50.dp -> type.title
                size > 40.dp -> type.subtitle.copy(fontSize = type.callout.fontSize)
                else -> type.strongFootnote
            },
            color = if (isInked) Color.White else ink,
            maxLines = 1
        )
    }
}

/** How round the square is, as a share of its width. */
private const val CORNER = 0.3f

/** What [MeasuredList] is called, over it. */
@Composable
fun measuredTitle(): String = shopWords.current.measuredTitle

/**
 * What is measured of the app and what is not, as a person is told it.
 *
 * @param isCarded Whether the two lists stand in cards of their own, in a page and not in a sheet.
 */
@Composable
fun MeasuredList(isCarded: Boolean, modifier: Modifier = Modifier) {
    val words = shopWords.current
    val measured = listOf(
        Entry(RafIcons.Path, words.measuredPages, words.measuredPagesWords),
        Entry(RafIcons.Gauge, words.measuredTimes, words.measuredTimesWords),
        Entry(RafIcons.Bug, words.measuredFaults, words.measuredFaultsWords),
        Entry(RafIcons.Person, words.measuredDevice, words.measuredDeviceWords)
    )
    val unmeasured = listOf(
        Entry(RafIcons.Card, words.measuredCard, words.measuredCardWords),
        Entry(RafIcons.Lock, words.measuredKeys, words.measuredKeysWords)
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (isCarded) PantrixTheme.spacing.lg else 18.dp)) {
        Entries(words.measured, measured, isCarded, isMeasured = true)
        if (!isCarded) PantrixHorizontalDivider()
        Entries(words.unmeasured, unmeasured, isCarded, isMeasured = false)
    }
}

private class Entry(val icon: ImageVector, val title: String, val words: String)

@Composable
private fun Entries(title: String, entries: List<Entry>, isCarded: Boolean, isMeasured: Boolean) {
    val gap = if (isCarded) PantrixTheme.spacing.sm else PantrixTheme.spacing.md
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        PantrixText(
            title,
            style = type.strongFootnote,
            color = PantrixTheme.colors.textSecondary,
            role = TextRole.Heading(level = 3)
        )
        if (isCarded) {
            ListCard {
                entries.forEachIndexed { place, entry ->
                    if (place > 0) PantrixHorizontalDivider()
                    EntryRow(entry, isMeasured, Modifier.heightIn(min = 60.dp).padding(horizontal = 16.dp))
                }
            }
        } else {
            entries.forEach { EntryRow(it, isMeasured) }
        }
    }
}

@Composable
private fun EntryRow(entry: Entry, isMeasured: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconSquare(entry.icon)
        Column(Modifier.weight(1f)) {
            PantrixText(entry.title, style = type.strongBody)
            PantrixText(
                entry.words,
                style = type.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
        PantrixIcon(
            if (isMeasured) RafIcons.Check else RafIcons.Hidden,
            contentDescription = null,
            size = 20.dp,
            tint = if (isMeasured) PantrixTheme.colors.success.color else PantrixTheme.colors.textSecondary
        )
    }
}
