package com.pantrixapp.raf.feature.account.pages.cards

import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.PaymentRepository
import com.pantrixapp.raf.domain.SavedCard
import com.pantrixapp.raf.domain.SavedCards
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleDeclinedCard
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Action
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Effect
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class CardsViewModelTest {
    private val held = MutableStateFlow<List<SavedCard>>(listOf(sampleCard, sampleDeclinedCard))
    private val payments = mock<PaymentRepository>(MockMode.autoUnit) {
        every { cards } returns held
        everySuspend { forget(any()) } calls { (id: String) -> held.value = held.value.filter { it.id != id } }
    }
    private val day = object : Clock {
        override fun now() = Instant.parse("2026-12-26T08:00:00Z")
    }

    private fun opened() = CardsViewModel(SavedCards(payments), day).apply { appear() }

    @Test
    fun `a card goes once the person agrees`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.AskToDelete(sampleCard))
        viewModel.onAction(Action.Keep)
        viewModel.onAction(Action.Delete)
        assertEquals(2, viewModel.state.value.cards?.size)
        viewModel.onAction(Action.AskToDelete(sampleCard))
        viewModel.onAction(Action.Delete)
        assertNull(viewModel.state.value.leaving)
        assertEquals(listOf(sampleDeclinedCard), viewModel.state.value.cards)
    }

    @Test
    fun `a real card's number is not kept and a test card is`() = runViewModelTest {
        val viewModel = opened()
        viewModel.onAction(Action.Write)
        assertEquals(TestCard.Ready, viewModel.state.value.draft)
        viewModel.onAction(Action.SetDraft(CardDraft("4111111111111111", "1230", "123")))
        assertTrue(viewModel.state.value.faults.isEmpty(), "nothing is told while one writes")
        viewModel.onAction(Action.Save)
        assertEquals(setOf(CardDraft.Fault.NumberIsNoTestCard), viewModel.state.value.faults)
        verifySuspend(exactly(0)) { payments.keep(any()) }
        val good = CardDraft("4242424242424242", "1230", "123")
        viewModel.onAction(Action.SetDraft(good))
        assertTrue(viewModel.state.value.faults.isEmpty())
        viewModel.onAction(Action.Save)
        assertNull(viewModel.state.value.draft)
        verifySuspend(exactly(1)) { payments.keep(good) }
    }

    @Test
    fun `the way back leads out of the form first`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Write)
        viewModel.onAction(Action.Back)
        assertNull(viewModel.state.value.draft)
        assertEquals(emptyList(), recording.effects)
        viewModel.onAction(Action.Back)
        assertEquals(listOf<Effect>(Effect.Back), recording.effects)
    }
}
