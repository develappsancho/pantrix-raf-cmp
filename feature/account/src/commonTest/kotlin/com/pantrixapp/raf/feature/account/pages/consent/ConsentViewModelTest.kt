package com.pantrixapp.raf.feature.account.pages.consent

import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Action
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Answered
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ConsentViewModelTest {
    private var answer: Outcome<Fetched<List<Product>>, ShopFailure> = Outcome.Success(Fetched(sampleShelf))
    private val products = mock<ProductRepository> { everySuspend { products(any(), any()) } calls { answer } }
    private val settings = MutableStateFlow(Preferences())
    private val preferences = object : PreferencesRepository {
        override val preferences = settings

        override suspend fun change(change: (Preferences) -> Preferences) = settings.update(change)
    }
    private val language = MutableStateFlow(AppLanguage.English)
    private val languages = mock<LanguageRepository>(MockMode.autoUnit) {
        every { spoken } calls { language.value }
        every { changes } returns language
        every { speak(any()) } calls { (chosen: AppLanguage) -> language.value = chosen }
    }

    private fun opened() = ConsentViewModel(LoadCatalog(products), preferences, languages).apply { appear() }

    @Test
    fun `an answer is kept and told and until there is one nothing is allowed`() = runViewModelTest {
        assertEquals(Preferences(allowsMeasuring = false, hasAnswered = false), settings.value)
        val viewModel = opened()
        viewModel.onAction(Action.Answer(isAllowed = false))
        assertEquals(Preferences(allowsMeasuring = false, hasAnswered = true), settings.value)
        assertEquals(Answered, viewModel.effects.first())
        opened().onAction(Action.Answer(isAllowed = true))
        assertEquals(Preferences(allowsMeasuring = true, hasAnswered = true), settings.value)
    }

    @Test
    fun `the shelf is filled when the shop is reached and the question does not wait for it`() = runViewModelTest {
        answer = Outcome.Failed(ShopFailure.Offline)
        val viewModel = opened()
        assertEquals(listOf(null, null, null), viewModel.state.value.photos)
        answer = Outcome.Success(Fetched(sampleShelf))
        viewModel.appear()
        val expected = listOf(45, 47, 65).map { number -> sampleShelf.first { it.id.number == number }.photo }
        assertEquals(expected, viewModel.state.value.photos)
    }

    @Test
    fun `another language is spoken once it is taken`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.OpenSheet(Sheet.Language(AppLanguage.English)))
        viewModel.onAction(Action.ChooseLanguage(AppLanguage.Turkish))
        assertEquals(AppLanguage.English, viewModel.state.value.language)
        viewModel.onAction(Action.TakeLanguage)
        assertNull(viewModel.state.value.sheet)
        assertEquals(AppLanguage.Turkish, viewModel.state.value.language)
        viewModel.onAction(Action.ChooseLanguage(AppLanguage.Arabic))
        assertNull(viewModel.state.value.sheet, "a press that comes as the sheet closes")
        viewModel.onAction(Action.TakeLanguage)
        verify(exactly(1)) { languages.speak(any()) }
    }
}
