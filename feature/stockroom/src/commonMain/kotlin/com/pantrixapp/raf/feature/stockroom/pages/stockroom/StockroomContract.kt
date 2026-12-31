package com.pantrixapp.raf.feature.stockroom.pages.stockroom

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ServerDraft

/** Where what goes wrong in the shop is set, by whoever shows it. */
object StockroomContract {
    /**
     * @property page What is open.
     * @property scenarios What is set.
     * @property customerId What to look for in Pantrix Console to find who is in the shop, or null for a guest.
     * @property host The name of the server the events go to, or null for the demo's.
     * @property faults What is wrong with the draft, of what the person is told.
     * @property isSaved Whether the draft has just been kept.
     */
    data class State(
        val page: Page = Page.Scenarios,
        val scenarios: Set<Scenario> = emptySet(),
        val customerId: String? = null,
        val isMeasured: Boolean = false,
        val host: String? = null,
        val asksToClear: Boolean = false,
        val draft: ServerDraft = ServerDraft(),
        val faults: Set<ServerDraft.Fault> = emptySet(),
        val isSaved: Boolean = false
    ) : MviState

    sealed interface Page {
        data object Scenarios : Page

        /** What a scenario does, step by step. */
        data class One(val scenario: Scenario) : Page

        /** The server the events go to. */
        data object Server : Page
    }

    sealed interface Action : MviAction {
        data class Open(val page: Page) : Action

        data object Back : Action

        data object Close : Action

        data class Set(val scenario: Scenario, val isOn: Boolean) : Action

        /** Sets a scenario and goes where it happens. */
        data class Play(val scenario: Scenario) : Action

        data object AskToClear : Action

        data object Clear : Action

        data object Keep : Action

        data class SetDraft(val draft: ServerDraft) : Action

        data object Save : Action

        data object ToDemoServer : Action

        /** Closes the app, for the server that was written to count as it is opened again. */
        data object CloseApp : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Close : Effect

        /** To the place in the shop where a scenario happens. */
        data class Play(val scenario: Scenario) : Effect

        data object CloseApp : Effect
    }
}

/** How the app is closed from within, for what counts from the next opening on. */
enum class AppClosing {
    /** It closes, and the person opens it again. */
    Closes,

    /** It begins again at once: a browser's page is loaded anew. */
    BeginsAgain,

    /** It cannot: iOS leaves that to the person. */
    LeftToPerson
}
