package com.pantrixapp.raf.feature.orders.pages.order

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleOrdered
import com.pantrixapp.raf.domain.sampleOrders
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Action
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Effect
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock

class OrderViewModelTest {
    private var time = sampleTime(26)
    private val clock = object : Clock {
        override fun now() = time
    }
    private val order = sampleOrders.first()
    private val orders = mock<OrderRepository> {
        everySuspend { order(any()) } calls { (id: String) -> sampleOrders.firstOrNull { it.id == id } }
    }
    private val products = mock<ProductRepository> {
        every { listed(any()) } returns null
        everySuspend { products(any(), any()) } returns Outcome.Success(Fetched(sampleOrdered.values.toList()))
    }

    private fun opened(id: String = order.id) =
        OrderViewModel(id, LoadOrder(orders), LoadOrderedProducts(products), clock).apply { appear() }

    private fun OrderViewModel.names() =
        order.lines.mapNotNull { line -> state.value.products.valueOrNull?.get(line.id)?.name }

    @Test
    fun `what was in it is there at once where a shelf has just had it`() = runViewModelTest {
        every { products.listed(any()) } calls { (id: ProductId) -> sampleOrdered[id] }
        val viewModel = opened()
        assertEquals(order, viewModel.state.value.order)
        assertEquals(listOf("Table lamp", "Black mug", "Chopping board"), viewModel.names())
        verifySuspend(exactly(0)) { products.products(any(), any()) }
    }

    @Test
    fun `an order is told also where what was in it is not to be had until it is`() = runViewModelTest {
        everySuspend { products.products(any(), any()) } returns Outcome.Failed(ShopFailure.Server)
        val viewModel = opened()
        assertEquals(order, viewModel.state.value.order)
        assertEquals(LoadState.Failed(ShopFailure.Server), viewModel.state.value.products)
        val lamp = sampleOrdered.getValue(ProductId(47))
        everySuspend { products.products(any(), any()) } returns Outcome.Success(Fetched(listOf(lamp)))
        viewModel.onAction(Action.Retry)
        assertEquals(listOf("Table lamp"), viewModel.names())
    }

    @Test
    fun `it has gone on as the person comes back and the way back is told`() = runViewModelTest {
        val viewModel = opened()
        val recording = viewModel.record(this)
        time = sampleTime(30)
        viewModel.appear()
        assertEquals(time, viewModel.state.value.now)
        viewModel.onAction(Action.Back)
        assertEquals(listOf<Effect>(Effect.Back), recording.effects)
    }

    @Test
    fun `an order this device does not have leads back to those it has`() = runViewModelTest {
        val viewModel = opened("RF-0101-01")
        val recording = viewModel.record(this)
        assertNull(viewModel.state.value.order)
        assertEquals(listOf<Effect>(Effect.Back), recording.effects)
    }
}
