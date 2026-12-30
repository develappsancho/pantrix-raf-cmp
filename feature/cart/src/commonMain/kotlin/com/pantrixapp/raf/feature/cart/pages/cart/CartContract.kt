package com.pantrixapp.raf.feature.cart.pages.cart

import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.CheckCart
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure

/** What a person is about to buy. */
object CartContract {
    /**
     * @property cart Null until the device's cart is read.
     * @property products The products as the shop has them.
     * @property shortages What the shop had too few of, until the person changes it.
     * @property removed What was just taken out, for as long as it may be put back.
     * @property isGuest Whether no one is signed in, or null until it is known.
     * @property asksForCustomer Whether a guest who goes to the checkout is asked who the order is for.
     */
    data class State(
        val cart: Cart? = null,
        val products: LoadState<CheckCart.Answer, ShopFailure> = LoadState.Loading,
        val shortages: List<Shortage> = emptyList(),
        val address: Address? = null,
        val removed: Removed? = null,
        val isGuest: Boolean? = null,
        val asksForCustomer: Boolean = false
    ) : MviState {
        /** The lines whose product is known, in the cart's order. */
        val rows: List<Row> = products.valueOrNull?.products.orEmpty().let { known ->
            cart?.lines.orEmpty().mapNotNull { line -> known[line.id]?.let { Row(line, it) } }
        }

        val bill: Bill = Bill(cart ?: Cart())
    }

    data class Row(val line: Cart.Line, val product: Product)

    /** A product there were too few of, by its name. */
    data class Shortage(val id: ProductId, val name: String, val wanted: Int, val left: Int)

    /** A product that was taken out, by its name. */
    data class Removed(val line: Cart.Removed, val name: String)

    sealed interface Action : MviAction {
        data object Retry : Action

        data class SetQuantity(val id: ProductId, val quantity: Int) : Action

        data class Remove(val id: ProductId) : Action

        /** Puts back what was taken out last. */
        data object PutBack : Action

        /** It can no longer be put back. */
        data object ForgetRemoved : Action

        /** Goes on to the checkout, once it is known who the order is for. */
        data object Checkout : Action

        data object CloseCustomerQuestion : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Checkout : Effect

        data object SignIn : Effect

        data object Shop : Effect

        data object Stockroom : Effect
    }
}
