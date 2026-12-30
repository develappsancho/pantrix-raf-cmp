package com.pantrixapp.raf.feature.account.pages.account

import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.AppVersion
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.WatchOrders
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Effect
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Question
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.State
import kotlinx.coroutines.flow.filterNotNull

/**
 * @param watchCustomer Tells who is in the shop.
 * @param watchOrders Tells what they have bought.
 * @param cards Tells which cards the shop knows.
 * @param session Signs out, and asks whether the sign-in still holds.
 * @param preferences Keeps what is set here.
 * @param languages Has the app speak another language.
 */
class AccountViewModel(
    private val watchCustomer: WatchCustomer,
    private val watchOrders: WatchOrders,
    private val cards: SavedCards,
    private val session: Session,
    private val preferences: PreferencesRepository,
    private val languages: LanguageRepository,
    version: AppVersion
) : MviViewModel<State, Action, Effect>(
        State(
            // It is read before the app draws anything: a switch does not turn as the page opens.
            preferences = preferences.preferences.value ?: Preferences(),
            language = languages.spoken,
            version = version.name
        )
    ) {
    override fun onStart() {
        observe(watchCustomer(), "customer") { customer ->
            setState { copy(customer = customer, isKnown = true) }
        }
        observe(watchOrders(), "orders") { orders -> setState { copy(orderCount = orders.size) } }
        observe(cards.watch(), "cards") { cards -> setState { copy(cardCount = cards.size) } }
        observe(preferences.preferences.filterNotNull(), "preferences") { set ->
            setState { copy(preferences = set) }
        }
        confirm()
    }

    override fun onReturn() = confirm()

    override fun onHandleAction(action: Action) {
        when (action) {
            is Action.ShowPane -> setState { copy(pane = action.pane) }

            is Action.OpenSheet -> setState { copy(sheet = action.sheet) }

            // A press that comes as the sheet closes opens it no more.
            is Action.Draft -> setState { if (sheet == null) this else copy(sheet = action.sheet) }

            Action.TakeDraft -> takeDraft()

            Action.CloseSheet -> setState { copy(sheet = null) }

            is Action.SetMeasuring ->
                if (action.isAllowed) allowMeasuring(true) else ask(Question.StopMeasuring)

            Action.AskToSignOut -> ask(Question.SignOut)

            Action.Agree -> agree()

            Action.CloseQuestion -> setState { copy(question = null) }

            is Action.Open -> setEffect(action.place)
        }
    }

    /** Whoever comes to the page sees who they are: here the server is asked whether that still holds. */
    private fun confirm() {
        launchLatest("confirm") { session.confirm() }
    }

    private fun ask(question: Question) = setState { copy(question = question) }

    private fun takeDraft() {
        val sheet = currentState.sheet
        setState { copy(sheet = null) }
        when (sheet) {
            is Sheet.Look -> change { it.copy(appearance = sheet.chosen) }
            is Sheet.Language -> if (sheet.chosen != languages.spoken) languages.speak(sheet.chosen)
            Sheet.Measured, null -> Unit
        }
    }

    private fun agree() {
        val question = currentState.question
        setState { copy(question = null) }
        when (question) {
            Question.SignOut -> launchLatest("sign out") { session.signOut() }
            Question.StopMeasuring -> allowMeasuring(false)
            null -> Unit
        }
    }

    private fun allowMeasuring(isAllowed: Boolean) = change { it.copy(allowsMeasuring = isAllowed) }

    private fun change(change: (Preferences) -> Preferences) {
        launchLatest("change") { preferences.change(change) }
    }
}
