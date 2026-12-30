package com.pantrixapp.raf.feature.signin.pages.signin

import com.pantrixapp.raf.core.common.mvi.MviAction
import com.pantrixapp.raf.core.common.mvi.MviEffect
import com.pantrixapp.raf.core.common.mvi.MviState
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.CustomerOffer
import com.pantrixapp.raf.domain.ShopFailure

/** Signing in as one of the sample customers. */
object SignInContract {
    /**
     * @property offers The customers there are. They are there a moment after the page.
     * @property chosen The number of the one that is chosen.
     * @property isEntering Whether the server is asked.
     * @property failure Why the last try did not succeed, until the next one.
     */
    data class State(
        val offers: List<CustomerOffer> = emptyList(),
        val chosen: Int? = null,
        val isEntering: Boolean = false,
        val failure: ShopFailure? = null
    ) : MviState {
        val customer: Customer? = offers.firstOrNull { it.customer.id == chosen }?.customer
    }

    sealed interface Action : MviAction {
        data class Choose(val id: Int) : Action

        data object Enter : Action

        data class Open(val place: Effect) : Action
    }

    /** Where the page asks to go. */
    sealed interface Effect : MviEffect {
        data object Back : Effect

        /** Into the shop as a guest. */
        data object Shop : Effect

        /** The customer is signed in. */
        data object Entered : Effect
    }
}
