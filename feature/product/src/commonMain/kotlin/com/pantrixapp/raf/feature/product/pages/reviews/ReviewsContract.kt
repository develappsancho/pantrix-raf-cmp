package com.pantrixapp.raf.feature.product.pages.reviews

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ShopFailure

/** What was written about a product, and its measures. */
object ReviewsContract {
    data class State(val product: LoadState<Product, ShopFailure> = LoadState.Loading) : MviState

    sealed interface Action : MviAction {
        data object Retry : Action
    }
}
