package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.NoteCard
import com.pantrixapp.raf.core.designsystem.parts.RafField
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.WarningCard
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.ServerDraft
import com.pantrixapp.raf.domain.ServerDraft.Fault
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.State
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import com.pantrixui.components.container.alert.AlertTone
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/** The address and the key of one's own Pantrix. */
@Composable
internal fun ServerForm(state: State, onAction: (Action) -> Unit) {
    val words = stockroomWords.current
    if (state.isSaved) {
        WarningCard(words.saved, words.savedWords, RafIcons.Check, tagKey = "saved", tone = AlertTone.Success)
    } else {
        PantrixText(words.connectWords, style = type.body, color = PantrixTheme.colors.textSecondary)
    }
    Fields(state.draft, state.faults) { onAction(Action.SetDraft(it)) }
    NoteCard(words.keyNote, words.keyNoteWords, RafIcons.Lock)
    ListCard {
        PantrixListItem(
            headline = words.toDemo,
            supportingText = words.toDemoWords,
            leading = { IconSquare(RafIcons.Swap) },
            trailing = { RowArrow() },
            onClick = { onAction(Action.ToDemoServer) },
            headlineStyle = type.strongBody,
            supportingTextStyle = type.footnote,
            tagKey = "demo"
        )
    }
}

@Composable
private fun Fields(draft: ServerDraft, faults: Set<Fault>, onChange: (ServerDraft) -> Unit) {
    val words = stockroomWords.current
    val written by rememberUpdatedState(draft)
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        RafField(
            words.address,
            draft.address,
            { onChange(written.copy(address = it)) },
            tagKey = "address",
            modifier = Modifier.fillMaxWidth(),
            placeholder = "https://",
            fault = when {
                Fault.AddressIsOpen in faults -> words.addressOpen
                Fault.AddressIsNone in faults -> words.addressNone
                else -> null
            },
            isAddress = true
        )
        RafField(
            words.key,
            draft.key,
            { onChange(written.copy(key = it)) },
            tagKey = "key",
            modifier = Modifier.fillMaxWidth(),
            placeholder = words.keyHint,
            fault = when {
                Fault.KeyIsForCI in faults -> words.keyCi
                Fault.KeyIsNone in faults -> words.keyNone
                else -> null
            },
            isSecret = true,
            isLast = true
        )
    }
}
