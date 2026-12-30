package com.pantrixapp.raf.feature.account.pages.cards.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleDeclinedCard
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.State

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class CardsSample(val label: String, val state: State) {
    Known("Cards", known),
    None("None", State(emptyList())),
    Waiting("Not read yet", State()),
    Deleting("Asked before one is deleted", known.copy(leaving = sampleCard)),
    Adding("Adding one", known.copy(draft = TestCard.Ready)),

    /** A real card's number was written, and is not taken. */
    Faults(
        "What is wrong with it",
        known.copy(
            draft = CardDraft(number = "4111111111111111", expiry = "0120", code = "12"),
            faults = setOf(
                CardDraft.Fault.NumberIsNoTestCard,
                CardDraft.Fault.ExpiryIsPast,
                CardDraft.Fault.CodeIsShort
            )
        )
    )
}

private val known get() = State(listOf(sampleCard, sampleDeclinedCard))

internal class CardsSamples : PreviewParameterProvider<CardsSample> {
    override val values = CardsSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = CardsSample.entries[index].label
}
