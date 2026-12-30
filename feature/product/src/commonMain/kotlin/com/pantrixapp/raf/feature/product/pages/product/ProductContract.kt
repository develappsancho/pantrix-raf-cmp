package com.pantrixapp.raf.feature.product.pages.product

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure

/** One product. */
object ProductContract {
    /**
     * @property quantity How many are put in the cart by the next press.
     * @property isAdding Whether a press on "add to cart" is on its way.
     * @property isAwaited Whether the person asked to be told once the product is there again.
     */
    data class State(
        val product: LoadState<Product, ShopFailure> = LoadState.Loading,
        val quantity: Int = 1,
        val cartCount: Int = 0,
        val isAdding: Boolean = false,
        val added: Added? = null,
        val showsPhoto: Boolean = false,
        val isAwaited: Boolean = false
    ) : MviState {
        /** The most that can be asked for at once. */
        val most: Int get() = maxOf(1, product.valueOrNull?.stock ?: 1)
    }

    /** What was just put in the cart, and what the cart holds since. */
    data class Added(val product: Product, val quantity: Int, val cart: Cart)

    sealed interface Action : MviAction {
        data object Retry : Action

        data object More : Action

        data object Fewer : Action

        data object AddToCart : Action

        data object CloseAdded : Action

        data object OpenPhoto : Action

        data object ClosePhoto : Action

        data object AwaitStock : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Back : Effect

        /** Back to the first page, to go on shopping. */
        data object Shop : Effect

        data object Cart : Effect

        data object Search : Effect

        data class Reviews(val id: ProductId) : Effect

        /** The shelf the product was on. */
        data object Catalog : Effect
    }
}
