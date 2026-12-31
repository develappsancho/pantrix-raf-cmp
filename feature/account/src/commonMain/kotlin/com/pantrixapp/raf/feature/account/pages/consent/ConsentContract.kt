package com.pantrixapp.raf.feature.account.pages.consent

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.ProductPhoto

/** The question whether the app may be measured, before its first page. */
object ConsentContract {
    /**
     * @property photos What stands in the three bays of the shelf. One that is not known yet leaves its bay empty.
     * @property language The language the app speaks.
     */
    data class State(
        val photos: List<ProductPhoto?> = listOf(null, null, null),
        val language: AppLanguage = AppLanguage.English,
        val sheet: Sheet? = null
    ) : MviState

    /** What is open over the page. */
    sealed interface Sheet {
        data class Language(val chosen: AppLanguage) : Sheet

        data object Measured : Sheet
    }

    sealed interface Action : MviAction {
        data class Answer(val isAllowed: Boolean) : Action

        data class OpenSheet(val sheet: Sheet) : Action

        data class ChooseLanguage(val language: AppLanguage) : Action

        data object TakeLanguage : Action

        data object CloseSheet : Action
    }

    /** The person has answered. */
    data object Answered : MviEffect
}
