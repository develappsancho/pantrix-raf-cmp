package com.pantrixapp.raf.feature.orders.pages.orders

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadCatalog
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.StageMark
import com.pantrixapp.raf.domain.WatchOrders
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.domain.sampleOrders
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Action
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Effect
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Filter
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
import kotlin.test.assertTrue
import kotlin.time.Clock

class OrdersViewModelTest {
    private var time = sampleTime(26)
    private val clock = object : Clock {
        override fun now() = time
    }
    private val held = MutableStateFlow(sampleOrders)
    private val products = mock<ProductRepository>()
    private val marks = mutableListOf<StageMark>()

    private fun answer() {
        everySuspend { products.products(any(), any()) } returns Outcome.Success(Fetched(sampleCatalog))
    }

    private fun opened() = OrdersViewModel(
        WatchOrders(mock<OrderRepository> { every { orders } returns held }),
        LoadCatalog(products),
        clock,
        marks::add
    ).apply { appear() }

    private fun OrdersViewModel.shown() = state.value.shown?.map(Order::id)

    @Test
    fun `the orders on their way are told from those that came`() = runViewModelTest {
        answer()
        val viewModel = opened()
        assertEquals(listOf("RF-2612-01", "RF-1812-03", "RF-0712-02"), viewModel.shown())
        viewModel.onAction(Action.SetFilter(Filter.OnTheWay))
        assertEquals(listOf("RF-2612-01"), viewModel.shown())
        viewModel.onAction(Action.SetFilter(Filter.Delivered))
        assertEquals(listOf("RF-1812-03", "RF-0712-02"), viewModel.shown())
    }

    @Test
    fun `an order has gone on as the person comes back`() = runViewModelTest {
        answer()
        val viewModel = opened()
        viewModel.onAction(Action.SetFilter(Filter.OnTheWay))
        time = sampleTime(31)
        viewModel.appear()
        assertEquals(emptyList(), viewModel.shown())
        // What was read is still there, and is not asked for again.
        verifySuspend(exactly(2)) { products.products(any(), any()) }
    }

    @Test
    fun `an order that is placed meanwhile is there and is none of the future`() = runViewModelTest {
        answer()
        held.value = emptyList()
        val viewModel = opened()
        assertEquals(emptyList(), viewModel.shown())
        time = sampleTime(27)
        held.value = listOf(sampleOrders.first().copy(placedAt = time))
        assertEquals(listOf("RF-2612-01"), viewModel.shown())
        assertEquals(time, viewModel.state.value.now)
    }

    @Test
    fun `products that cannot be had are asked for again by a press and by coming back`() = runViewModelTest {
        everySuspend { products.products(any(), any()) } returns Outcome.Failed(ShopFailure.Offline)
        val viewModel = opened()
        assertEquals(LoadState.Failed(ShopFailure.Offline), viewModel.state.value.products)
        viewModel.onAction(Action.Retry)
        assertEquals(LoadState.Failed(ShopFailure.Offline), viewModel.state.value.products)
        answer()
        viewModel.appear()
        assertTrue(viewModel.state.value.products is LoadState.Loaded)
    }

    @Test
    fun `each way out is asked for once`() = runViewModelTest {
        answer()
        val viewModel = opened()
        val recording = viewModel.record(this)
        val ways = listOf(Effect.One("RF-2612-01"), Effect.Shop, Effect.Stockroom)
        ways.forEach { viewModel.onAction(Action.Open(it)) }
        assertEquals(ways, recording.effects)
    }

    @Test
    fun `it is told each time that the orders are opened`() = runViewModelTest {
        answer()
        val viewModel = opened()
        assertEquals(listOf(StageMark.OrdersOpened), marks)
        viewModel.appear()
        assertEquals(listOf(StageMark.OrdersOpened, StageMark.OrdersOpened), marks)
    }
}
