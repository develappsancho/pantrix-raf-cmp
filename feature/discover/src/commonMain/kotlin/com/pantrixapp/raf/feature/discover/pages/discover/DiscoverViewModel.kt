package com.pantrixapp.raf.feature.discover.pages.discover

import com.pantrixapp.raf.core.analytics.CrashReporting
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.MviViewModel
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Action
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Effect
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.State

/**
 * @param loadShelf Gives the shelf.
 * @param watchCustomer Tells who is in the shop.
 * @param crashes Tells whether the app ended by itself the last time it ran.
 */
class DiscoverViewModel(
    private val loadShelf: LoadWeeklyShelf,
    private val watchCustomer: WatchCustomer,
    crashes: CrashReporting
) : MviViewModel<State, Action, Effect>(State(showsCrash = crashes.didCrashLastTime)) {
    override fun onStart() {
        readShelf()
        observe(watchCustomer(), "customer") { customer -> setState { copy(isGuest = customer == null) } }
    }

    override fun onReturn() {
        // Coming back to a shelf that is whole asks for nothing. An older one, or none, is tried again.
        val shelf = currentState.shelf
        if (shelf != LoadState.Loading && shelf.valueOrNull?.source != Origin.Server) readShelf()
    }

    override fun onHandleAction(action: Action) {
        when (action) {
            Action.Refresh -> readShelf()
            Action.CloseNotice -> setState { copy(showsCrash = false) }
            is Action.Open -> setEffect(action.place)
        }
    }

    private fun readShelf() {
        // What was loaded before stays while the new answer is on its way.
        val isShown = currentState.shelf.valueOrNull != null
        setState { copy(isRefreshing = isShown) }
        load(
            key = "shelf",
            into = { copy(shelf = it, isRefreshing = false) },
            showsLoading = !isShown
        ) { loadShelf() }
    }
}
