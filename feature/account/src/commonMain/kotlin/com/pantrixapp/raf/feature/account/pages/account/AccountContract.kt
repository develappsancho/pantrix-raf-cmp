package com.pantrixapp.raf.feature.account.pages.account

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Preferences

/** Who is in the shop, and what they have set. */
object AccountContract {
    /**
     * @property customer Who is signed in, or null for a guest.
     * @property isKnown Whether it is known who is in: it is not for a moment as the page opens.
     * @property language The language the app speaks.
     * @property version The app's version, as `1.0.0`.
     * @property pane What stands beside the page where the window has room for both.
     */
    data class State(
        val customer: Customer? = null,
        val isKnown: Boolean = false,
        val orderCount: Int = 0,
        val cardCount: Int = 0,
        val preferences: Preferences = Preferences(),
        val language: AppLanguage = AppLanguage.English,
        val version: String = "",
        val pane: Pane = Pane.Measured,
        val sheet: Sheet? = null,
        val question: Question? = null
    ) : MviState {
        val isGuest: Boolean = isKnown && customer == null
    }

    enum class Pane { Measured, Cards }

    /** What is open over the page, with what was chosen in it so far. */
    sealed interface Sheet {
        data class Language(val chosen: AppLanguage) : Sheet

        data class Look(val chosen: Appearance) : Sheet

        data object Measured : Sheet
    }

    enum class Question { SignOut, StopMeasuring }

    sealed interface Action : MviAction {
        data class ShowPane(val pane: Pane) : Action

        data class OpenSheet(val sheet: Sheet) : Action

        /** Something was chosen in the open sheet. */
        data class Draft(val sheet: Sheet) : Action

        data object TakeDraft : Action

        data object CloseSheet : Action

        data class SetMeasuring(val isAllowed: Boolean) : Action

        data object AskToSignOut : Action

        /** Does what the open question asks. */
        data object Agree : Action

        data object CloseQuestion : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object SignIn : Effect

        data object Cards : Effect

        data object Stockroom : Effect
    }
}
