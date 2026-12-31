package com.pantrixapp.raf.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.WatchCart
import com.pantrixapp.raf.domain.WatchCustomer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * What the app's frame tells of the shop.
 *
 * @property cartCount How many things are in the cart.
 * @property customer Who is signed in, or null for a guest.
 * @property isGuest Whether no one is signed in, once it is known.
 * @property scenarios What is set in the stockroom.
 */
internal data class AppState(
    val cartCount: Int = 0,
    val customer: Customer? = null,
    val isGuest: Boolean = false,
    val scenarios: Set<Scenario> = emptySet()
)

internal class AppViewModel(watchCart: WatchCart, watchCustomer: WatchCustomer, scenarios: ScenarioRepository) :
    ViewModel() {
    val state: StateFlow<AppState> = combine(
        watchCart(),
        watchCustomer(),
        scenarios.scenarios
    ) { cart, customer, set ->
        AppState(cart.count, customer, isGuest = customer == null, scenarios = set.orEmpty())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STAYS_MILLIS), initialValue = AppState())

    private companion object {
        /** Longer than a screen that turns is away. */
        const val STAYS_MILLIS = 5_000L
    }
}
