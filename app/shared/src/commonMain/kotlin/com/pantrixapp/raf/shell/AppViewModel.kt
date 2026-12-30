package com.pantrixapp.raf.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pantrixapp.raf.domain.WatchCart
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** What the app's bar tells of the shop: how many things are in the cart. */
class AppViewModel(watchCart: WatchCart) : ViewModel() {
    val cartCount: StateFlow<Int> = watchCart()
        .map { it.count }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STAYS_MILLIS), initialValue = 0)

    private companion object {
        /** Longer than a screen that turns is away. */
        const val STAYS_MILLIS = 5_000L
    }
}
