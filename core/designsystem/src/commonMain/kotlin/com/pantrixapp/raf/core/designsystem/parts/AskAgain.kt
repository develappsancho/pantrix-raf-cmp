package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Asks again for something that did not come, while it is on the screen, so that it is there as the connection is
 * back: after 3 seconds, and then less and less often, up to every 48.
 *
 * It does not ask behind another app. Whoever comes back may have been away to mend the connection, and waits 3 seconds
 * at the most.
 *
 * @param missed How many times in a row it did not come, or 0 where there is nothing to ask for. Each time it is one
 *   more the wait begins anew.
 * @param onAsk Called once for each of them.
 */
@Composable
fun AskAgain(missed: Int, onAsk: () -> Unit) {
    if (missed == 0) return
    val ask by rememberUpdatedState(onAsk)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(missed, lifecycle) {
        var wait = Shortest * (1 shl minOf(missed - 1, DOUBLED))
        var isAsked = false
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            if (isAsked) return@repeatOnLifecycle
            val now = wait
            wait = Shortest
            delay(now)
            isAsked = true
            ask()
        }
    }
}

private val Shortest: Duration = 3.seconds

/** How many times the wait is doubled: to 48 seconds. */
private const val DOUBLED = 4
