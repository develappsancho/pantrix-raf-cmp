package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import com.github.terrakok.navigation3.browser.ChronologicalBrowserNavigation
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.address
import com.pantrixapp.raf.core.navigation.pagesAt
import com.pantrixapp.raf.core.navigation.routeAt
import kotlinx.browser.window
import kotlinx.coroutines.channels.Channel
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js
import kotlin.js.toJsString

/**
 * The browser's address bar and its history: each page that is opened is a step in it, and the browser's own Back and
 * Forward go through them.
 *
 * navigation3-browser binds a list of pages to the history, and writes the whole trail into each step, an address to a
 * line. This keeps that list and the [Router] the same, and does what the library does not:
 *
 * - **The first page.** The library puts the page of the address over those that are open already. The trail is made
 *   here before the app begins, and written into the step the library then finds.
 * - **An address typed by hand** is put over the open pages in the same way, and one that names no page stays in the
 *   bar. Both are met here, before the library hears of them.
 * - **The app's own way back** would be another step forward. Where the step before is the page it leads to, the
 *   browser goes back to it.
 *
 * It is made once, before the app begins, so that it hears of an address before the library does.
 */
@OptIn(ExperimentalWasmJsInterop::class)
class BrowserAddressBar : AddressBar {
    private val typed = Channel<String>(Channel.UNLIMITED)

    /** A page that is loaded again begins with the trail its step has, and a new one with the page of its address. */
    override val begin: List<Route> = keptTrail() ?: pagesAt(window.location.hash)

    init {
        write(begin)
        window.addEventListener("popstate", { event ->
            // Every step of the app's own has a trail in it: one without was typed.
            if (window.history.state == null) {
                event.stopImmediatePropagation()
                typed.trySend(window.location.hash)
            }
        })
    }

    @Composable
    override fun Follow(router: Router) {
        val shown = remember(router) { mutableStateListOf<Route>().apply { addAll(router.trail) } }
        LaunchedEffect(router) {
            for (address in typed) {
                val asked = pagesAt(address)
                if (asked == router.trail) write(asked) else router.show(asked)
            }
        }
        LaunchedEffect(router) {
            snapshotFlow { router.trail }.collect { trail ->
                val isBack = trail == shown.dropLast(1)
                if (trail == shown.toList() || (isBack && goBackTo(trail.last().address))) return@collect
                shown.clear()
                shown.addAll(trail)
            }
        }
        LaunchedEffect(router) {
            snapshotFlow { shown.toList() }.collect { trail ->
                if (trail.isNotEmpty() && trail != router.trail) router.show(trail)
            }
        }
        ChronologicalBrowserNavigation(shown, saveKey = { it.address }, restoreKey = ::routeAt)
    }

    /** The trail of the step the browser is at, or null where it has none that can be read. */
    private fun keptTrail(): List<Route>? = addressesOfStep()?.map { routeAt(it) ?: return null }

    private fun write(trail: List<Route>) = window.history.replaceState(
        trail.joinToString("\n") { it.address }.toJsString(),
        "",
        window.location.origin + window.location.pathname + window.location.search + trail.last().address
    )
}

/** The addresses of the trail in the step the browser is at, or null where it has none. */
@OptIn(ExperimentalWasmJsInterop::class)
internal fun addressesOfStep(): List<String>? = window.history.state?.toString()?.lines()

/**
 * Goes to the step before, where that is this document at [address]. A browser that does not show its steps, or another
 * step before, is left where it is.
 *
 * @return Whether it goes there.
 */
@OptIn(ExperimentalWasmJsInterop::class)
private fun goBackTo(address: String): Boolean = js(
    """
    (() => {
        const navigation = window.navigation;
        const now = navigation && navigation.currentEntry;
        const before = now && navigation.entries()[now.index - 1];
        if (!before || !before.sameDocument || new URL(before.url).hash !== address) return false;
        const going = navigation.traverseTo(before.key);
        going.committed.catch(() => {});
        going.finished.catch(() => {});
        return true;
    })()
    """
)
