package com.pantrixapp.raf.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Where the person is: a place, and the pages opened in each of them.
 *
 * @param place Where the app begins.
 * @param pages The pages that are open over a place's first one, the last on top.
 */
@Stable
class Router(place: Place = Place.Discover, pages: Map<Place, List<Route>> = emptyMap()) {
    var place: Place by mutableStateOf(place)
        private set

    private val opened = mutableStateMapOf<Place, List<Route>>().apply { putAll(pages) }
    private val looked = mutableStateMapOf<Route, Route>()

    /** What was looked at last from each list: a product of a shelf, an order of the orders. */
    val lookedAt: Map<Route, Route> get() = looked

    /** Whether someone went to the search to type, and the field has not taken the keyboard for it yet. */
    var isAskedToType: Boolean by mutableStateOf(false)

    /** Whether the stockroom is open. It is no page of a place: it stands over the shop, wherever the person is. */
    var showsStockroom: Boolean by mutableStateOf(false)
        private set

    /**
     * How many times the person was led from the stockroom to where something happens. The pages begin anew each time:
     * the one that is gone to may be open already, and it happens as it opens.
     */
    var visit: Int by mutableIntStateOf(0)
        private set

    /** The pages of a place, its first one at the bottom. */
    operator fun get(place: Place): List<Route> = listOf(Route.Root(place)) + opened[place].orEmpty()

    /**
     * The pages the way back leads through, the one that is shown last. From another place's first page it leads to
     * where the shop begins. The stockroom is the last step where it is open.
     */
    val trail: List<Route>
        get() {
            val under = if (place == Place.Discover) emptyList() else this[Place.Discover]
            return under + this[place] + if (showsStockroom) listOf(Route.Stockroom) else emptyList()
        }

    /** The page that is shown. */
    val page: Route get() = this[place].last()

    /**
     * The place the bar marks. A list belongs to looking for something, whichever place it was opened over: the way
     * back from it leads there.
     */
    val markedPlace: Place get() = if (this[place].any { it is Route.Catalog }) Place.Search else place

    /** Goes to a place. Chosen while it is open, the place goes back to its first page. */
    fun select(next: Place) {
        if (next == place) opened.remove(next)
        place = next
    }

    /** Goes to the search, at its first page, to type. */
    fun search() {
        opened.remove(Place.Search)
        place = Place.Search
        isAskedToType = true
    }

    /**
     * Looks at something from the list that is open.
     *
     * @param isBeside Whether it stands beside the list. Where there is no room for both it has a page of its own.
     */
    fun lookAt(page: Route, isBeside: Boolean) {
        // The second press of an impatient finger comes while the page is open already.
        if (this.page.lists(page)) looked[this.page] = page
        if (!isBeside) open(page)
    }

    /**
     * Takes what is looked at from its page to its place beside its list, as the window gets room for both, and back to
     * a page of its own. It is the same one as a folding phone is opened and closed.
     *
     * @param isIt Which lists have room for it, or have it no more.
     */
    fun moveLooked(isBeside: Boolean, isIt: (list: Route) -> Boolean) = Place.entries.forEach { place ->
        val pages = this[place]
        val top = pages.last()
        if (isBeside) {
            val list = pages.dropLast(1).lastOrNull() ?: return@forEach
            if (isIt(list) && list.lists(top)) {
                looked[list] = top
                opened[place] = opened[place].orEmpty().dropLast(1)
            }
        } else if (isIt(top)) {
            looked[top]?.let { opened[place] = opened[place].orEmpty() + it }
        }
    }

    fun open(route: Route) {
        if (route == Route.Stockroom) {
            showsStockroom = true
            return
        }
        // The second press of an impatient finger opens nothing more.
        if (page != route) opened[place] = opened[place].orEmpty() + route
    }

    /** Closes the page on top. From a place's first page the way back leads to where the shop begins. */
    fun back() {
        if (showsStockroom) return closeStockroom()
        val pages = opened[place].orEmpty()
        if (pages.isEmpty()) place = Place.Discover else opened[place] = pages.dropLast(1)
    }

    fun closeStockroom() {
        showsStockroom = false
    }

    /** Leaves the stockroom to see something happen in the shop: its pages begin anew. */
    fun visitShop() {
        closeStockroom()
        visit++
    }

    /** Shows a page over a place's first one, in the room of those that are open there. */
    fun show(place: Place, route: Route) {
        opened[place] = listOf(route)
    }

    /** Closes some pages and those over them, wherever they are open, and forgets that they were looked at. */
    fun close(isIt: (Route) -> Boolean) {
        Place.entries.forEach { place -> opened[place] = opened[place].orEmpty().takeWhile { !isIt(it) } }
        looked.filterValues(isIt).keys.forEach(looked::remove)
    }

    /** Closes the open pages and goes to a place's first one. */
    fun leave(next: Place) {
        opened.remove(place)
        opened.remove(next)
        place = next
    }

    /** Shows a [trail] as it was, or one an address has begun. The other places keep their pages. */
    fun show(trail: List<Route>) {
        showsStockroom = trail.lastOrNull() == Route.Stockroom
        showPages(trail - Route.Stockroom)
    }

    private fun showPages(trail: List<Route>) {
        val first = trail.indexOfLast { it is Route.Root }
        place = (trail.getOrNull(first) as? Route.Root)?.place ?: Place.Discover
        opened[place] = trail.drop(first + 1)
        if (first > 0) opened[Place.Discover] = trail.take(first).filter { it !is Route.Root }
    }

    @Serializable
    private data class Kept(
        val place: Place,
        val pages: Map<Place, List<Route>>,
        val looked: List<Looked>,
        val showsStockroom: Boolean,
        val visit: Int
    )

    @Serializable
    private data class Looked(val list: Route, val page: Route)

    companion object {
        /** Keeps where the person is while Android makes the app again. */
        val Saver: Saver<Router, String> = Saver(
            save = { router ->
                val looked = router.looked.map { (list, page) -> Looked(list, page) }
                val kept = Kept(router.place, router.opened.toMap(), looked, router.showsStockroom, router.visit)
                Json.encodeToString(kept)
            },
            restore = { text ->
                val kept = Json.decodeFromString<Kept>(text)
                Router(kept.place, kept.pages).apply {
                    kept.looked.forEach { looked[it.list] = it.page }
                    showsStockroom = kept.showsStockroom
                    visit = kept.visit
                }
            }
        )
    }
}

/** @param begin The trail the app begins with. */
@Composable
fun rememberRouter(begin: List<Route>): Router =
    rememberSaveable(saver = Router.Saver) { Router().apply { show(begin) } }
