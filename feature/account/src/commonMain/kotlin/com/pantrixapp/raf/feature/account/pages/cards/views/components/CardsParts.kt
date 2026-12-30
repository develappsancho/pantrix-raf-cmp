package com.pantrixapp.raf.feature.account.pages.cards.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.Answer
import com.pantrixapp.raf.core.designsystem.parts.CardFace
import com.pantrixapp.raf.core.designsystem.parts.CardFields
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.NoteCard
import com.pantrixapp.raf.core.designsystem.parts.RafQuestion
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.parts.shownExpiry
import com.pantrixapp.raf.core.designsystem.parts.shownNumber
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Action
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.State
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/** The cards, and under them what is kept of one. */
@Composable
internal fun KnownCards(state: State, onAction: (Action) -> Unit) {
    val cards = state.cards
    when {
        cards == null -> WaitingBar(Modifier.fillMaxWidth().height(CardHeight), PantrixTheme.shapes.xl)

        cards.isEmpty() -> EmptyShelfMessage(
            accountWords.current.cardsNone,
            accountWords.current.cardsNoneWords,
            RafIcons.Card,
            Modifier.fillMaxWidth().padding(vertical = PantrixTheme.spacing.xxl)
        )

        else -> Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            cards.forEach { CardRow(it) { onAction(Action.AskToDelete(it)) } }
        }
    }
    NoteCard(
        accountWords.current.cardsNote,
        accountWords.current.cardsNoteWords,
        RafIcons.Lock
    )
}

private val CardHeight = 80.dp

@Composable
private fun CardRow(card: SavedCard, onDelete: () -> Unit) {
    val until = accountWords.current.run {
        if (card.wasDeclined) cardUntilDeclined(card.shownExpiry) else cardUntil(card.shownExpiry)
    }
    ListCard {
        Row(
            Modifier.fillMaxWidth().heightIn(min = CardHeight).padding(start = PantrixTheme.spacing.lg, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardFace(card.tone)
                Column {
                    PantrixText(card.shownNumber, style = type.strongBody)
                    PantrixText(
                        until,
                        style = type.footnote,
                        color = PantrixTheme.colors.textSecondary
                    )
                }
            }
            PantrixIconButton(
                RafIcons.Trash,
                contentDescription = accountWords.current.cardDelete(card.shownNumber),
                onClick = onDelete,
                colors = ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textSecondary),
                tagKey = "delete_${card.id}"
            )
        }
    }
}

/** A card that is written: a test card alone. */
@Composable
internal fun CardForm(draft: CardDraft, faults: Set<CardDraft.Fault>, onAction: (Action) -> Unit) {
    CardFields(draft, faults, onChange = { onAction(Action.SetDraft(it)) })
    NoteCard(
        accountWords.current.cardTest,
        accountWords.current.cardTestWords,
        RafIcons.Card
    )
}

/** Begins a card, or keeps the one that is written. */
@Composable
internal fun CardsButton(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    if (state.draft != null) {
        MainButton(accountWords.current.cardSave, { onAction(Action.Save) }, tagKey = "save", modifier)
        return
    }
    PantrixButton(
        accountWords.current.cardAdd,
        onClick = { onAction(Action.Write) },
        modifier = modifier,
        variant = ButtonVariant.Outline,
        fullWidth = true,
        leadingIcon = { PantrixIcon(RafIcons.Plus, contentDescription = null, Modifier.size(20.dp)) },
        colors = quietButtonColors(),
        tagKey = "add"
    )
}

@Composable
internal fun DeleteQuestion(leaving: SavedCard?, onAction: (Action) -> Unit) = RafQuestion(
    visible = leaving != null,
    onDismiss = { onAction(Action.Keep) },
    title = accountWords.current.cardDeleteAsk,
    message = accountWords.current.cardDeleteWords(rememberLast(leaving)?.shownNumber.orEmpty()),
    icon = RafIcons.Trash,
    tagKey = "delete_card",
    first = Answer(accountWords.current.cardDeleteYes, "delete_card_yes", isDangerous = true) {
        onAction(Action.Delete)
    },
    second = Answer(accountWords.current.cardDeleteNo, "delete_card_no") { onAction(Action.Keep) }
)
