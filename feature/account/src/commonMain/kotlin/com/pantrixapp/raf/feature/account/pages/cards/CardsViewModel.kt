package com.pantrixapp.raf.feature.account.pages.cards

import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Action
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Effect
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.State
import kotlin.time.Clock

/**
 * @param cards The cards, and what is done with them.
 * @param clock Tells the day a card is looked at on.
 */
class CardsViewModel(
    private val cards: SavedCards,
    private val clock: Clock
) : MviViewModel<State, Action, Effect>(State()) {
    override fun onStart() {
        observe(cards.watch(), "cards") { cards -> setState { copy(cards = cards) } }
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            is Action.AskToDelete -> setState { copy(leaving = action.card) }

            Action.Delete -> delete()

            Action.Keep -> setState { copy(leaving = null) }

            // The form comes filled in with a test card, as the checkout's does.
            Action.Write -> setState { copy(draft = TestCard.Ready) }

            is Action.SetDraft -> setState {
                // What was wrong is told until it is right; what is still being written is not.
                copy(draft = action.draft, faults = faults intersect faultsOf(action.draft))
            }

            Action.Save -> save()

            Action.Back ->
                if (currentState.draft == null) setEffect(Effect.Back) else closeForm()
        }
    }

    private fun faultsOf(draft: CardDraft) = draft.faults(clock.now())

    private fun closeForm() = setState { copy(draft = null, faults = emptySet()) }

    private fun delete() {
        val card = currentState.leaving ?: return
        setState { copy(leaving = null) }
        launchLatest("delete" to card.id) { cards.forget(card.id) }
    }

    private fun save() {
        val draft = currentState.draft ?: return
        val faults = faultsOf(draft)
        if (faults.isNotEmpty()) return setState { copy(faults = faults) }
        closeForm()
        launchLatest("save") { cards.keep(draft) }
    }
}
