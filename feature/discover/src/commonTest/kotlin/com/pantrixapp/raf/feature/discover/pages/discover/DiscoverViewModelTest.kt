package com.pantrixapp.raf.feature.discover.pages.discover

import com.pantrixapp.raf.core.analytics.CrashReporting
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleCustomer
import com.pantrixapp.raf.domain.sampleShelf
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Action
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Effect
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Notice
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private typealias Answer = Outcome<Fetched<List<Product>>, ShopFailure>

class DiscoverViewModelTest {
    private val products = mock<ProductRepository>()
    private val customer = MutableStateFlow<Customer?>(null)
    private val whole: Answer = Outcome.Success(Fetched(sampleShelf))
    private val older: Answer = Outcome.Success(Fetched(sampleShelf, Origin.Device(ShopFailure.Offline)))

    private fun answer(answer: Answer) = everySuspend { products.products(any()) } returns answer

    private fun viewModel(didCrash: Boolean = false) = DiscoverViewModel(
        loadShelf = LoadWeeklyShelf(products),
        watchCustomer = WatchCustomer(mock<SessionRepository> { every { customers } returns customer }),
        crashes = mock<CrashReporting> { every { didCrashLastTime } returns didCrash }
    )

    @Test
    fun `the shelf is loaded as the page appears and once`() = runViewModelTest {
        answer(whole)
        val viewModel = viewModel()
        assertEquals(LoadState.Loading, viewModel.state.value.shelf)
        viewModel.appear()
        assertNotNull(viewModel.state.value.shelf.valueOrNull)
        assertNull(viewModel.state.value.notice)
        viewModel.appear()
        verifySuspend(exactly(2)) { products.products(any()) }
    }

    @Test
    fun `an older shelf says why and is tried again as the page is come back to`() = runViewModelTest {
        answer(older)
        val viewModel = viewModel(didCrash = true)
        viewModel.appear()
        assertEquals(Notice.Older(ShopFailure.Offline), viewModel.state.value.notice)
        answer(whole)
        viewModel.appear()
        assertEquals(Notice.Crashed, viewModel.state.value.notice, "the crash is told once the shelf is whole")
        viewModel.onAction(Action.CloseNotice)
        assertNull(viewModel.state.value.notice)
    }

    @Test
    fun `a failure is told and trying again waits before it shows a shelf`() = runViewModelTest {
        answer(Outcome.Failed(ShopFailure.Server))
        val viewModel = viewModel()
        viewModel.appear()
        assertEquals(LoadState.Failed(ShopFailure.Server), viewModel.state.value.shelf)
        val later = CompletableDeferred<Answer>()
        everySuspend { products.products(any()) } calls { later.await() }
        viewModel.onAction(Action.Refresh)
        assertEquals(LoadState.Loading, viewModel.state.value.shelf)
        later.complete(whole)
        assertNotNull(viewModel.state.value.shelf.valueOrNull)
    }

    @Test
    fun `a pull keeps the shelf on the page until the next one has come`() = runViewModelTest {
        answer(whole)
        val viewModel = viewModel()
        viewModel.appear()
        val later = CompletableDeferred<Answer>()
        everySuspend { products.products(any()) } calls { later.await() }
        viewModel.onAction(Action.Refresh)
        assertTrue(viewModel.state.value.isRefreshing)
        assertNotNull(viewModel.state.value.shelf.valueOrNull)
        later.complete(older)
        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(Notice.Older(ShopFailure.Offline), viewModel.state.value.notice)
    }

    @Test
    fun `an older shelf is asked for again without a word and each miss is counted`() = runViewModelTest {
        answer(older)
        val viewModel = viewModel()
        viewModel.appear()
        assertEquals(1, viewModel.state.value.missed)
        val recording = viewModel.record(this)
        viewModel.onAction(Action.AskAgain)
        assertEquals(2, viewModel.state.value.missed)
        answer(whole)
        viewModel.onAction(Action.AskAgain)
        assertEquals(0 to null, viewModel.state.value.run { missed to notice })
        assertTrue(recording.states.none { it.isRefreshing || it.shelf == LoadState.Loading })
    }

    @Test
    fun `whoever draws the page down is not kept waiting by it`() = runViewModelTest {
        answer(older)
        val viewModel = viewModel()
        viewModel.appear()
        val later = CompletableDeferred<Answer>()
        everySuspend { products.products(any()) } calls { later.await() }
        viewModel.onAction(Action.Refresh)
        viewModel.onAction(Action.AskAgain)
        assertTrue(viewModel.state.value.isRefreshing, "the wheel turns until the answer is there")
        later.complete(whole)
        assertFalse(viewModel.state.value.isRefreshing)
        assertNull(viewModel.state.value.notice)
    }

    @Test
    fun `a guest is offered to sign in and a customer is not`() = runViewModelTest {
        answer(whole)
        val viewModel = viewModel()
        viewModel.appear()
        assertTrue(viewModel.state.value.isGuest)
        customer.value = sampleCustomer
        assertFalse(viewModel.state.value.isGuest)
    }

    @Test
    fun `where the page asks to go is handed on`() = runViewModelTest {
        val viewModel = viewModel()
        val recording = viewModel.record(this)
        val lamp = Effect.Product(ProductId(47))
        viewModel.onAction(Action.Open(lamp))
        assertEquals(listOf<Effect>(lamp), recording.effects)
    }
}
