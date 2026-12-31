package com.pantrixapp.raf.feature.account.pages.consent

import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Action
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Answered
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.State

/**
 * @param loadCatalog Gives the products on the shelf over the question.
 * @param preferences Keeps the answer.
 * @param languages Has the app speak another language.
 */
class ConsentViewModel(
    private val loadCatalog: LoadCatalog,
    private val preferences: PreferencesRepository,
    private val languages: LanguageRepository
) : MviViewModel<State, Action, Answered>(State(language = languages.spoken)) {
    override fun onStart() {
        observe(languages.changes, "language") { setState { copy(language = it) } }
        fillShelf()
    }

    override fun onReturn() {
        if (null in currentState.photos) fillShelf()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            is Action.Answer -> answer(action.isAllowed)

            is Action.OpenSheet -> setState { copy(sheet = action.sheet) }

            // A press that comes as the sheet closes opens it no more.
            is Action.ChooseLanguage ->
                setState { if (sheet == null) this else copy(sheet = Sheet.Language(action.language)) }

            Action.TakeLanguage -> takeLanguage()

            Action.CloseSheet -> setState { copy(sheet = null) }
        }
    }

    /** Without an answer of the server the bays stay empty: the question is asked all the same. */
    private fun fillShelf() {
        launchLatest("shelf") {
            val products = (loadCatalog(null) as? Outcome.Success)?.value?.value.orEmpty()
            setState { copy(photos = Shelf.map { id -> products.firstOrNull { it.id == id }?.photo }) }
        }
    }

    /** It is told before it is kept: as it is kept the page is gone, and what comes next is to be there. */
    private fun answer(isAllowed: Boolean) {
        setEffect(Answered)
        launchLatest("answer") { preferences.change { it.answered(isAllowed) } }
    }

    private fun takeLanguage() {
        val sheet = currentState.sheet
        setState { copy(sheet = null) }
        if (sheet is Sheet.Language && sheet.chosen != languages.spoken) languages.speak(sheet.chosen)
    }

    private companion object {
        /** A plant on its stand, a lamp and a lunch box. */
        val Shelf = listOf(ProductId(45), ProductId(47), ProductId(65))
    }
}
