package com.pantrixapp.raf.feature.signin.pages.signin

import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.LoadCustomers
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleNewcomer
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Action
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Effect
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SignInViewModelTest {
    private val session = mock<SessionRepository> {
        everySuspend { samples() } returns listOf(sampleCustomer, sampleNewcomer)
        everySuspend { signIn(any()) } returns Outcome.Success(Unit)
    }
    private val orders = mock<OrderRepository> {
        everySuspend { countOf(any()) } calls { (customer: Customer) -> if (customer.id == 1) 3 else 0 }
    }

    private fun opened() = SignInViewModel(LoadCustomers(session, orders), Session(session)).apply { appear() }

    @Test
    fun `the first customer is chosen until another one is`() = runViewModelTest {
        val viewModel = opened()
        assertEquals(listOf(3, 0), viewModel.state.value.offers.map { it.orderCount })
        assertEquals(sampleCustomer, viewModel.state.value.customer)
        viewModel.onAction(Action.Choose(2))
        assertEquals(sampleNewcomer, viewModel.state.value.customer)
    }

    @Test
    fun `the page is left once the customer is in`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        viewModel.onAction(Action.Choose(2))
        viewModel.onAction(Action.Enter)
        assertTrue(recording.states.any { it.isEntering })
        assertEquals(listOf<Effect>(Effect.Entered), recording.effects)
        verifySuspend(exactly(1)) { session.signIn(sampleNewcomer) }
    }

    @Test
    fun `why it did not succeed is told until the next try`() = runViewModelTest {
        listOf(ShopFailure.Offline, ShopFailure.Server).forEach { failure ->
            everySuspend { session.signIn(any()) } returns Outcome.Failed(failure)
            val viewModel = opened()
            val recording = viewModel.record(this)
            viewModel.onAction(Action.Enter)
            assertEquals(failure, viewModel.state.value.failure)
            assertFalse(viewModel.state.value.isEntering)
            everySuspend { session.signIn(any()) } returns Outcome.Success(Unit)
            viewModel.onAction(Action.Enter)
            assertNull(viewModel.state.value.failure)
            assertEquals(listOf<Effect>(Effect.Entered), recording.effects)
        }
    }

    @Test
    fun `while the server is asked no one else is chosen and it is asked once`() = runViewModelTest {
        val answer = CompletableDeferred<Outcome<Unit, ShopFailure>>()
        everySuspend { session.signIn(any()) } calls { answer.await() }
        val viewModel = opened()
        viewModel.onAction(Action.Enter)
        viewModel.onAction(Action.Choose(2))
        viewModel.onAction(Action.Enter)
        assertEquals(sampleCustomer, viewModel.state.value.customer)
        answer.complete(Outcome.Success(Unit))
        verifySuspend(exactly(1)) { session.signIn(any()) }
    }
}
