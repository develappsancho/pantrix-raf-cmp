package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.CardDraft.Fault
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A card that is written.
 *
 * @param card What is written.
 * @param faults What is wrong with it, of what the person is told.
 * @param onChange Called with what is written since.
 * @param isTurnedDown Whether the bank has just said no to it.
 * @param isInOneRow Whether the three fields stand in one row.
 */
@Composable
fun CardFields(
    card: CardDraft,
    faults: Set<Fault>,
    onChange: (CardDraft) -> Unit,
    modifier: Modifier = Modifier,
    isTurnedDown: Boolean = false,
    isInOneRow: Boolean = false
) {
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
    if (isInOneRow) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = gap) {
            Number(card, faults, isTurnedDown, onChange, Modifier.weight(1f))
            Expiry(card, faults, onChange, Modifier.width(160.dp))
            Code(card, faults, onChange, Modifier.width(120.dp))
        }
    } else {
        Column(modifier.fillMaxWidth(), verticalArrangement = gap) {
            Number(card, faults, isTurnedDown, onChange, Modifier.fillMaxWidth())
            Row(horizontalArrangement = gap) {
                Expiry(card, faults, onChange, Modifier.weight(1f))
                Code(card, faults, onChange, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Number(
    card: CardDraft,
    faults: Set<Fault>,
    isTurnedDown: Boolean,
    onChange: (CardDraft) -> Unit,
    modifier: Modifier
) {
    val strings = PantrixTheme.strings
    RafField(
        label = shopWords.current.cardNumber,
        value = card.number,
        onValueChange = { onChange(card.copy(number = it)) },
        tagKey = "card_number",
        shown = rememberShown(ShownDigits::CardNumber),
        modifier = modifier,
        fault = when {
            Fault.NumberIsShort in faults ->
                shopWords.current.cardTooShort(strings.number(CardDraft.NUMBER_LENGTH))

            Fault.NumberIsNoTestCard in faults ->
                shopWords.current.cardNoTest(strings.digits("4242 4242 4242 4242"))

            isTurnedDown -> shopWords.current.cardTurnedDown

            else -> null
        },
        digits = CardDraft.NUMBER_LENGTH
    )
}

@Composable
private fun Expiry(card: CardDraft, faults: Set<Fault>, onChange: (CardDraft) -> Unit, modifier: Modifier) {
    RafField(
        label = shopWords.current.cardExpiry,
        value = card.expiry,
        onValueChange = { onChange(card.copy(expiry = it)) },
        tagKey = "card_expiry",
        shown = rememberShown(ShownDigits::CardMonth),
        modifier = modifier,
        placeholder = PantrixTheme.strings.digits("12 / 30"),
        fault = when {
            Fault.ExpiryIsPast in faults -> shopWords.current.cardOver
            Fault.ExpiryIsNoMonth in faults -> shopWords.current.cardNoMonth
            else -> null
        },
        digits = CardDraft.EXPIRY_LENGTH
    )
}

@Composable
private fun Code(card: CardDraft, faults: Set<Fault>, onChange: (CardDraft) -> Unit, modifier: Modifier) {
    RafField(
        // The same three letters in every language.
        label = "CVV",
        value = card.code,
        onValueChange = { onChange(card.copy(code = it)) },
        tagKey = "card_code",
        modifier = modifier,
        fault = if (Fault.CodeIsShort in faults) shopWords.current.cardCodeShort else null,
        digits = CardDraft.CODE_LENGTH,
        isSecret = true,
        isLast = true
    )
}
