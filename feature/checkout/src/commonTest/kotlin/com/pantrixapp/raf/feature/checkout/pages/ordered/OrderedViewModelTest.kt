package com.pantrixapp.raf.feature.checkout.pages.ordered

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.testing.record
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadOrder
import com.pantrixapp.raf.domain.LoadOrderedProducts
import com.pantrixapp.raf.domain.OrderRepository
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleOrder
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedContract.Effect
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

class OrderedViewModelTest {
    private val orders = mock<OrderRepository> { everySuspend { order(any()) } returns sampleOrder }
    private val products = mock<ProductRepository> { every { listed(any()) } returns null }

    private fun opened() =
        OrderedViewModel(sampleOrder.id, LoadOrder(orders), LoadOrderedProducts(products)).apply { appear() }

    @Test
    fun `what was bought is there at once where the shelf had it`() = runViewModelTest {
        sampleBought.forEach { every { products.listed(it.id) } returns it }
        val state = opened().state.value
        assertEquals(sampleOrder, state.order)
        assertEquals(LoadState.Loaded(sampleBought), state.products)
        verifySuspend(exactly(0)) { products.products(any()) }
    }

    @Test
    fun `in an app that was made again it is asked for and the order is told without it`() = runViewModelTest {
        everySuspend { products.products(any()) } returns Outcome.Success(Fetched(sampleBought))
        assertEquals(LoadState.Loaded(sampleBought), opened().state.value.products)
        everySuspend { products.products(any()) } returns Outcome.Failed(ShopFailure.Offline)
        val state = opened().state.value
        assertEquals(LoadState.Failed(ShopFailure.Offline), state.products)
        assertEquals(sampleOrder, state.order)
    }

    @Test
    fun `an order the device does not have leads away from its page`() = runViewModelTest {
        everySuspend { orders.order(any()) } returns null
        val viewModel = opened()
        val recording = viewModel.record(this)
        assertNull(viewModel.state.value.order)
        assertEquals(listOf<Effect>(Effect.NotHere), recording.effects)
    }
}
