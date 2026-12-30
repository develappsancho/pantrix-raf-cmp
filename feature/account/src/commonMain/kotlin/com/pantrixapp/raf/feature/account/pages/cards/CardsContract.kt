package com.pantrixapp.raf.feature.account.pages.cards

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.SavedCard

/** The cards the shop knows. */
object CardsContract {
    /**
     * @property cards Null until they are read.
     * @property leaving The card that is about to be deleted, while the person is asked.
     * @property draft The card that is written, or null while none is.
     * @property faults What is wrong with it, of what the person is told.
     */
    data class State(
        val cards: List<SavedCard>? = null,
        val leaving: SavedCard? = null,
        val draft: CardDraft? = null,
        val faults: Set<CardDraft.Fault> = emptySet()
    ) : MviState

    sealed interface Action : MviAction {
        data class AskToDelete(val card: SavedCard) : Action

        data object Delete : Action

        data object Keep : Action

        data object Write : Action

        data class SetDraft(val draft: CardDraft) : Action

        data object Save : Action

        data object Back : Action
    }

    sealed interface Effect : MviEffect {
        data object Back : Effect
    }
}
