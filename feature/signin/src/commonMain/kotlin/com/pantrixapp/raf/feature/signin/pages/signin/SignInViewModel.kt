package com.pantrixapp.raf.feature.signin.pages.signin

import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.domain.LoadCustomers
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.Session
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Action
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Effect
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.State

/**
 * @param loadCustomers Gives the customers one can be.
 * @param session Signs in as one of them.
 */
class SignInViewModel(
    private val loadCustomers: LoadCustomers,
    private val session: Session
) : MviViewModel<State, Action, Effect>(State()) {
    override fun onStart() {
        launchLatest("customers") {
            val offers = loadCustomers()
            setState { copy(offers = offers, chosen = chosen ?: offers.firstOrNull()?.customer?.id) }
        }
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            // The server is asked for the one that was chosen as it was asked.
            is Action.Choose ->
                if (!currentState.isEntering) setState { copy(chosen = action.id, failure = null) }

            Action.Enter -> enter()

            is Action.Open -> setEffect(action.place)
        }
    }

    private fun enter() {
        val customer = currentState.customer
        if (currentState.isEntering || customer == null) return
        setState { copy(isEntering = true, failure = null) }
        launchLatest("enter") {
            when (val answer = session.signIn(customer)) {
                is Outcome.Success -> {
                    setState { copy(isEntering = false) }
                    setEffect(Effect.Entered)
                }

                is Outcome.Failed -> setState { copy(isEntering = false, failure = answer.failure) }
            }
        }
    }
}
