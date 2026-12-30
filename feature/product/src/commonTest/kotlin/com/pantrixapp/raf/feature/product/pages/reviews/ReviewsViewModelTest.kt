package com.pantrixapp.raf.feature.product.pages.reviews

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.testing.runViewModelTest
import com.pantrixapp.raf.domain.Fetched
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductRepository
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.Action
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlin.test.Test
import kotlin.test.assertEquals

class ReviewsViewModelTest {
    private val lamp = ProductId(47)
    private val products = mock<ProductRepository>()

    @Test
    fun `a product that was given already is there at once`() = runViewModelTest {
        every { products.known(lamp) } returns sampleLamp()
        val viewModel = ReviewsViewModel(lamp.number, LoadProduct(products))
        assertEquals(LoadState.Loaded(sampleLamp()), viewModel.state.value.product)
        viewModel.appear()
        verifySuspend(exactly(0)) { products.product(any()) }
    }

    @Test
    fun `after the app was made again it is asked for and again on a press`() = runViewModelTest {
        every { products.known(lamp) } returns null
        everySuspend { products.product(lamp) } returns Outcome.Failed(ShopFailure.Server)
        val viewModel = ReviewsViewModel(lamp.number, LoadProduct(products)).apply { appear() }
        assertEquals(LoadState.Failed(ShopFailure.Server), viewModel.state.value.product)
        everySuspend { products.product(lamp) } returns Outcome.Success(Fetched(sampleLamp()))
        viewModel.onAction(Action.Retry)
        assertEquals(LoadState.Loaded(sampleLamp()), viewModel.state.value.product)
    }
}
