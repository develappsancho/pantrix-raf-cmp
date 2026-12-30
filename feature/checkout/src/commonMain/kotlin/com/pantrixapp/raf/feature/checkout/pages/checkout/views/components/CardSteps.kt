package com.pantrixapp.raf.feature.checkout.pages.checkout.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.CardFace
import com.pantrixapp.raf.core.designsystem.parts.CardFields
import com.pantrixapp.raf.core.designsystem.parts.ChoiceRow
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.NamedRow
import com.pantrixapp.raf.core.designsystem.parts.NoteCard
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.WarningCard
import com.pantrixapp.raf.core.designsystem.parts.countText
import com.pantrixapp.raf.core.designsystem.parts.digits
import com.pantrixapp.raf.core.designsystem.parts.shippingText
import com.pantrixapp.raf.core.designsystem.parts.shownExpiry
import com.pantrixapp.raf.core.designsystem.parts.shownNumber
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.CheckoutRoom
import com.pantrixui.components.data.listitem.ListItemDivider
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.spinner.PantrixSpinner
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/** Which card is paid with: one that is written, or one the shop knows. */
@Composable
internal fun CardStep(state: State, room: CheckoutRoom, onAction: (Action) -> Unit) {
    val chosen = state.savedCard
    val gap = if (room == CheckoutRoom.Tight) PantrixTheme.spacing.lg else PantrixTheme.spacing.xl
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        if (room != CheckoutRoom.Tabletop) {
            StepTitle(
                checkoutWords.current.whichCard,
                if (chosen == null) checkoutWords.current.cardWarning else null,
                isTight = room == CheckoutRoom.Tight
            )
        }
        if (state.isOffline) {
            WarningCard(
                checkoutWords.current.offline,
                checkoutWords.current.offlineWords,
                RafIcons.CloudOff,
                tagKey = "offline"
            )
        }
        if (chosen != null) {
            SavedCards(state.savedCards, chosen, onAction)
        } else {
            CardFields(
                state.card,
                state.toldCardFaults,
                onChange = { onAction(Action.SetCard(it)) },
                isInOneRow = room == CheckoutRoom.Tabletop
            )
            // Beside the cart it has no room in the drawing, and on a table it stands beside the button.
            if (room != CheckoutRoom.Pane && room != CheckoutRoom.Tabletop) {
                NoteCard(
                    checkoutWords.current.notMeasured,
                    checkoutWords.current.notMeasuredWords,
                    RafIcons.Hidden
                )
            }
        }
        if (room == CheckoutRoom.Page) BillRows(state.bill)
    }
}

/** That the page is not measured, in one line. */
@Composable
internal fun NotMeasuredLine(modifier: Modifier = Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(RafIcons.Hidden, null, size = 18.dp, tint = PantrixTheme.colors.textSecondary)
        PantrixText(
            checkoutWords.current.notMeasured,
            style = type.footnote,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

@Composable
private fun SavedCards(cards: List<SavedCard>, chosen: SavedCard, onAction: (Action) -> Unit) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        cards.forEach { card ->
            val month = card.shownExpiry
            val words = checkoutWords.current
            ChoiceRow(
                title = card.shownNumber,
                words = if (card.wasDeclined) words.cardUntilDeclined(month) else words.cardUntil(month),
                isChosen = card.id == chosen.id,
                onClick = { onAction(Action.ChooseCard(card)) },
                tagKey = "card_${card.lastFour}"
            ) { CardFace(card.tone) }
        }
    }
    QuietButton(
        checkoutWords.current.anotherCard,
        tagKey = "another_card",
        leadingIcon = { PantrixIcon(RafIcons.Plus, contentDescription = null, size = 20.dp) }
    ) { onAction(Action.WriteCard) }
}

/** What it comes to, in two rows. */
@Composable
private fun BillRows(bill: Bill) {
    ListCard {
        NamedRow(bill.countText(), bill.subtotal.text())
        PantrixHorizontalDivider()
        NamedRow(checkoutWords.current.shipping, bill.shippingText())
    }
}

/** The bank said no: why, the card again, and the other ways to pay. */
@Composable
internal fun DeclinedStep(state: State, onAction: (Action) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        Refusal()
        CardFields(
            state.card,
            state.toldCardFaults,
            onChange = { onAction(Action.SetCard(it)) },
            isTurnedDown = state.card == state.turnedDown
        )
        ListCard {
            state.offeredCard?.let { card ->
                Way(
                    title = checkoutWords.current.savedCard(
                        PantrixTheme.strings.digits(card.lastFour)
                    ),
                    words = checkoutWords.current.cardUntil(card.shownExpiry),
                    icon = RafIcons.Card,
                    tagKey = "saved_card",
                    isLast = false
                ) { onAction(Action.ChooseCard(card)) }
            }
            Way(
                title = checkoutWords.current.atTheDoor,
                words = checkoutWords.current.atTheDoorWords,
                icon = RafIcons.Truck,
                tagKey = "on_delivery",
                isLast = true
            ) { onAction(Action.PayOnDelivery) }
        }
    }
}

@Composable
private fun Refusal() {
    val danger = PantrixTheme.colors.danger
    Column(
        Modifier
            .fillMaxWidth()
            .background(danger.container, PantrixTheme.shapes.xl)
            .padding(horizontal = PantrixTheme.spacing.xl, vertical = 18.dp)
            .testTag("declined")
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(RafIcons.Card, contentDescription = null, size = 24.dp, tint = danger.color)
            PantrixText(
                checkoutWords.current.declined,
                style = type.title,
                color = danger.color,
                role = TextRole.Heading(level = 2)
            )
        }
        PantrixText(checkoutWords.current.declinedWords, style = type.body)
    }
}

/** Another way to pay. */
@Composable
private fun Way(
    title: String,
    words: String,
    icon: ImageVector,
    tagKey: String,
    isLast: Boolean,
    onClick: () -> Unit
) {
    PantrixListItem(
        headline = title,
        supportingText = words,
        leading = { IconSquare(icon) },
        trailing = { RowArrow() },
        onClick = onClick,
        divider = if (isLast) ListItemDivider.None else ListItemDivider.Full,
        style = ListItemStyle(medium = ListItemSizeStyle(twoLineHeight = 64.dp)),
        headlineStyle = type.strongBody,
        supportingTextStyle = type.footnote,
        tagKey = tagKey
    )
}

/** The bank is asked. */
@Composable
internal fun PayingStep(total: Money) {
    Column(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xxl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val primary = PantrixTheme.colors.primary.color
        // The ring it runs along, as thick as the library draws a spinner of this size.
        val ring = Modifier.border(SpinnerSize / 9, primary.copy(alpha = 0.28f), CircleShape)
        PantrixSpinner(ring, size = SpinnerSize, color = primary, tagKey = "paying")
        Column(
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PantrixText(
                checkoutWords.current.paying,
                style = type.headline,
                textAlign = TextAlign.Center,
                role = TextRole.Heading(level = 2)
            )
            PantrixText(
                checkoutWords.current.payingWords,
                style = type.body,
                color = PantrixTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
        PantrixText(total.text(), style = type.title)
    }
}

private val SpinnerSize = 50.dp
