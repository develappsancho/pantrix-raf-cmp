package com.pantrixapp.raf.feature.account.pages.account

import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.AppVersion
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.WatchOrders
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Effect
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Question
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountViewModelTest {
    private val customer = MutableStateFlow<Customer?>(sampleCustomer)
    private val session = mock<SessionRepository>(MockMode.autoUnit) {
        every { customers } returns customer
        everySuspend { signOut() } calls { customer.value = null }
    }
    private val settings = MutableStateFlow(Preferences(allowsMeasuring = true))
    private val preferences = object : PreferencesRepository {
        override val preferences = settings

        override suspend fun change(change: (Preferences) -> Preferences) = settings.update(change)
    }
    private val languages = mock<LanguageRepository>(MockMode.autoUnit) {
        every { spoken } returns AppLanguage.Turkish
    }

    private fun opened() = AccountViewModel(
        WatchCustomer(session),
        WatchOrders(mock<OrderRepository> { every { orders } returns flowOf(listOf(sampleOrder)) }),
        SavedCards(mock<PaymentRepository> { every { cards } returns flowOf(listOf(sampleCard)) }),
        Session(session),
        preferences,
        languages,
        AppVersion("1.0.0")
    ).apply { appear() }

    @Test
    fun `the page says who is in and asks whether that still holds each time it is come to`() = runViewModelTest {
        val viewModel = opened()
        val state = viewModel.state.value
        assertEquals(sampleCustomer, state.customer)
        assertEquals(listOf(1, 1), listOf(state.orderCount, state.cardCount))
        assertFalse(state.isGuest)
        viewModel.appear()
        verifySuspend(exactly(2)) { session.confirm() }
        // It did not: the server let no one in again.
        customer.value = null
        assertTrue(viewModel.state.value.isGuest)
    }

    @Test
    fun `signing out is asked about first`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.AskToSignOut)
        assertEquals(Question.SignOut, viewModel.state.value.question)
        viewModel.onAction(Action.CloseQuestion)
        viewModel.onAction(Action.Agree)
        verifySuspend(exactly(0)) { session.signOut() }
        viewModel.onAction(Action.AskToSignOut)
        viewModel.onAction(Action.Agree)
        assertNull(viewModel.state.value.question)
        assertTrue(viewModel.state.value.isGuest)
    }

    @Test
    fun `measuring stops once the person agrees and starts at once`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.SetMeasuring(false))
        assertEquals(Question.StopMeasuring, viewModel.state.value.question)
        assertTrue(settings.value.allowsMeasuring)
        viewModel.onAction(Action.Agree)
        assertFalse(viewModel.state.value.preferences.allowsMeasuring)
        assertFalse(settings.value.allowsMeasuring)
        viewModel.onAction(Action.SetMeasuring(true))
        assertNull(viewModel.state.value.question)
        assertTrue(settings.value.allowsMeasuring)
    }

    @Test
    fun `an appearance holds once it is taken and not as it is looked at`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.OpenSheet(Sheet.Look(Appearance.System)))
        viewModel.onAction(Action.Draft(Sheet.Look(Appearance.Dark)))
        assertEquals(Appearance.System, settings.value.appearance)
        viewModel.onAction(Action.CloseSheet)
        viewModel.onAction(Action.Draft(Sheet.Look(Appearance.Dark)))
        assertNull(viewModel.state.value.sheet, "a press that comes as it closes opens it no more")
        viewModel.onAction(Action.OpenSheet(Sheet.Look(Appearance.System)))
        viewModel.onAction(Action.Draft(Sheet.Look(Appearance.Light)))
        viewModel.onAction(Action.TakeDraft)
        assertEquals(Appearance.Light, settings.value.appearance)
        assertNull(viewModel.state.value.sheet)
    }

    @Test
    fun `another language is spoken once it is taken and the present one is not asked for`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.OpenSheet(Sheet.Language(AppLanguage.Turkish)))
        viewModel.onAction(Action.TakeDraft)
        viewModel.onAction(Action.OpenSheet(Sheet.Language(AppLanguage.Turkish)))
        viewModel.onAction(Action.Draft(Sheet.Language(AppLanguage.Arabic)))
        verify(exactly(0)) { languages.speak(any()) }
        viewModel.onAction(Action.TakeDraft)
        verify(exactly(1)) { languages.speak(AppLanguage.Arabic) }
    }

    @Test
    fun `each way out is asked for once`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        val ways = listOf(Effect.SignIn, Effect.Cards, Effect.Stockroom)
        ways.forEach { viewModel.onAction(Action.Open(it)) }
        assertEquals(ways, recording.effects)
    }
}
