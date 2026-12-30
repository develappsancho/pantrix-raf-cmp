package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.shelf.EmptyBay
import com.pantrixapp.raf.core.designsystem.shelf.Shelf
import com.pantrixapp.raf.core.designsystem.shelf.ShelfSpot
import com.pantrixapp.raf.core.designsystem.shelf.shelfSpot
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * Why a page has nothing to show, and what can be done: three bays of a shelf, words and a button.
 *
 * @param title What is so.
 * @param words Why, or what to do.
 * @param icon What stands in the middle bay.
 * @param tones The colours of the bays beside it, or null for bays that have none.
 * @param button What can be done.
 * @param tagKey The name a test finds the button by.
 */
@Composable
fun EmptyShelfMessage(
    title: String,
    words: String,
    icon: ImageVector,
    button: String,
    onClick: () -> Unit,
    tagKey: String,
    modifier: Modifier = Modifier,
    tones: Pair<BayTone, BayTone>? = null
) = EmptyShelfMessage(title, words, icon, modifier, tones) { PantrixButton(button, onClick, tagKey = tagKey) }

/** The same with no button, where the page has its own at its foot, or with another one. */
@Composable
fun EmptyShelfMessage(
    title: String,
    words: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tones: Pair<BayTone, BayTone>? = null,
    button: (@Composable () -> Unit)? = null
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = PantrixTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xxl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Shelf(columns = 3, rowWeights = listOf(1f), Modifier.size(300.dp, 150.dp).clearAndSetSemantics {}) {
            listOf(tones?.first, null, tones?.second).forEachIndexed { place, tone ->
                EmptyBay(Modifier.shelfSpot(ShelfSpot(place, 0)), tone, icon.takeIf { place == 1 })
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PantrixText(title, style = type.title, textAlign = TextAlign.Center, role = TextRole.Heading(level = 2))
            PantrixText(
                words,
                Modifier.widthIn(max = 300.dp),
                style = type.body,
                color = PantrixTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
        button?.invoke()
    }
}
