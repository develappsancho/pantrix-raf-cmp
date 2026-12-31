package com.pantrixapp.raf.feature.stockroom.pages.stockroom

import com.pantrixapp.raf.core.analytics.KnownCustomer
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.ServerDraft
import com.pantrixapp.raf.domain.ServerRepository
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Effect
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.State
import kotlinx.coroutines.flow.filterNotNull

/**
 * @param scenarios What is set.
 * @param watchCustomer Tells who is in the shop.
 * @param session Renews the sign-in, for a scenario that shortens it.
 * @param preferences Tells whether the app may be measured.
 * @param server Where the events go.
 */
class StockroomViewModel(
    private val scenarios: ScenarioRepository,
    private val watchCustomer: WatchCustomer,
    private val session: Session,
    private val preferences: PreferencesRepository,
    private val server: ServerRepository
) : MviViewModel<State, Action, Effect>(
        State(
            scenarios = scenarios.scenarios.value.orEmpty(),
            isMeasured = preferences.preferences.value?.allowsMeasuring ?: false
        )
    ) {
    override fun onStart() {
        observe(scenarios.scenarios.filterNotNull(), "scenarios") { set -> setState { copy(scenarios = set) } }
        observe(watchCustomer(), "customer") { customer ->
            setState { copy(customerId = customer?.username?.let(KnownCustomer::idOf)) }
        }
        observe(preferences.preferences.filterNotNull(), "preferences") { set ->
            setState { copy(isMeasured = set.allowsMeasuring) }
        }
        launchLatest("server") {
            val host = server.current()?.host
            setState { copy(host = host) }
        }
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            is Action.Open -> open(action.page)

            Action.Back -> setState { copy(page = Page.Scenarios) }

            Action.Close -> leave(Effect.Close)

            is Action.Set -> set(action.scenario, action.isOn)

            is Action.Play -> play(action.scenario)

            Action.AskToClear -> setState { copy(asksToClear = true) }

            Action.Clear -> clear()

            Action.Keep -> setState { copy(asksToClear = false) }

            is Action.SetDraft -> setState {
                // What was wrong is told until it is right; what is still being written is not.
                copy(draft = action.draft, faults = faults intersect action.draft.faults, isSaved = false)
            }

            Action.Save -> save()

            Action.ToDemoServer -> toDemoServer()

            Action.CloseApp -> leave(Effect.CloseApp)
        }
    }

    /** The next time it is opened it begins with what is set. */
    private fun leave(effect: Effect) {
        setState { copy(page = Page.Scenarios, asksToClear = false) }
        setEffect(effect)
    }

    private fun open(page: Page) {
        if (page != Page.Server) return setState { copy(page = page) }
        launchLatest("server") {
            val kept = server.current()
            val draft = ServerDraft(kept?.address.orEmpty(), kept?.key.orEmpty())
            setState { copy(page = page, draft = draft, faults = emptySet(), isSaved = false) }
        }
    }

    private fun set(scenario: Scenario, isOn: Boolean) {
        if (scenario in currentState.scenarios == isOn) return
        launchLatest("set" to scenario) {
            scenarios.set(scenario, isOn)
            renew(scenario)
        }
    }

    /** It is set before the shop is gone to: it happens as the page opens. */
    private fun play(scenario: Scenario) {
        val isNew = scenario !in currentState.scenarios
        launchLatest("play") {
            scenarios.set(scenario, isOn = true)
            leave(Effect.Play(scenario))
            if (isNew) renew(scenario)
        }
    }

    private fun clear() {
        val hadShortSignIn = Scenario.ExpiredSignIn in currentState.scenarios
        setState { copy(asksToClear = false) }
        launchLatest("clear") {
            scenarios.clear()
            if (hadShortSignIn) session.renew()
        }
    }

    /** Whoever is in the shop has keys for an hour: they are given new ones, for as long as the scenario says. */
    private suspend fun renew(scenario: Scenario) {
        if (scenario == Scenario.ExpiredSignIn) session.renew()
    }

    private fun save() {
        val draft = currentState.draft
        val written = draft.server ?: return setState { copy(faults = draft.faults) }
        launchLatest("save") {
            server.set(written)
            setState { copy(host = written.host, isSaved = true) }
        }
    }

    private fun toDemoServer() {
        launchLatest("save") {
            server.set(null)
            setState { copy(host = null, page = Page.Scenarios) }
        }
    }
}
