package com.pantrixapp.raf.core.common.mvi

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Hears Android's way back, the swipe of iOS and Escape, before the page is closed by it. A preview has none of them,
 * and no one to tell of them.
 *
 * @param isHeard Whether the page has something of its own to go back from.
 */
@Composable
fun OnWayBack(isHeard: Boolean, onBack: () -> Unit) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val way = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(way, isBackEnabled = isHeard, onBackCompleted = onBack)
}
