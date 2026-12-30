package com.pantrixapp.raf.feature.product.pages.reviews

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.NoEffect
import com.pantrixapp.raf.domain.LoadProduct
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.map
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.Action
import com.pantrixapp.raf.feature.product.pages.reviews.ReviewsContract.State

/**
 * The product was given to the page this one is opened from, and is there at once. It is asked for where the app was
 * made again meanwhile.
 */
class ReviewsViewModel(
    number: Int,
    private val loadProduct: LoadProduct
) : MviViewModel<State, Action, NoEffect>(
        State(loadProduct.known(ProductId(number))?.let { LoadState.Loaded(it) } ?: LoadState.Loading)
    ) {
    private val id = ProductId(number)

    override fun onStart() {
        if (currentState.product == LoadState.Loading) readProduct()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Retry -> readProduct()
        }
    }

    private fun readProduct() {
        load("product", into = { copy(product = it) }) { loadProduct(id).map { it.value } }
    }
}
