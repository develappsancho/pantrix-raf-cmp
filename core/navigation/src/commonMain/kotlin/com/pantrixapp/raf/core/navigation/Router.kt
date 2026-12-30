package com.pantrixapp.raf.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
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

    /** The pages of a place, its first one at the bottom. */
    operator fun get(place: Place): List<Route> = listOf(Route.Root(place)) + opened[place].orEmpty()

    /**
     * The pages the way back leads through, the one that is shown last. From another place's first page it leads to
     * where the shop begins.
     */
    val trail: List<Route>
        get() = (if (place == Place.Discover) emptyList() else this[Place.Discover]) + this[place]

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

    fun open(route: Route) {
        // The second press of an impatient finger opens nothing more.
        if (page != route) opened[place] = opened[place].orEmpty() + route
    }

    /** Closes the page on top. From a place's first page the way back leads to where the shop begins. */
    fun back() {
        val pages = opened[place].orEmpty()
        if (pages.isEmpty()) place = Place.Discover else opened[place] = pages.dropLast(1)
    }

    /** Shows a page over a place's first one, in the room of those that are open there. */
    fun show(place: Place, route: Route) {
        opened[place] = listOf(route)
    }

    /** Closes a page of a place and those over it, where it is open. */
    fun close(place: Place, route: Route) {
        opened[place] = opened[place].orEmpty().takeWhile { it != route }
    }

    /** Closes the open pages and goes to a place's first one. */
    fun leave(next: Place) {
        opened.remove(place)
        opened.remove(next)
        place = next
    }

    /** Shows a [trail] as it was, or one an address has begun. The other places keep their pages. */
    fun show(trail: List<Route>) {
        val first = trail.indexOfLast { it is Route.Root }
        place = (trail.getOrNull(first) as? Route.Root)?.place ?: Place.Discover
        opened[place] = trail.drop(first + 1)
        if (first > 0) opened[Place.Discover] = trail.take(first).filter { it !is Route.Root }
    }

    @Serializable
    private data class Kept(val place: Place, val pages: Map<Place, List<Route>>)

    companion object {
        /** Keeps where the person is while Android makes the app again. */
        val Saver: Saver<Router, String> = Saver(
            save = { Json.encodeToString(Kept(it.place, it.opened.toMap())) },
            restore = { kept -> Json.decodeFromString<Kept>(kept).let { Router(it.place, it.pages) } }
        )
    }
}

/** @param begin The trail the app begins with. */
@Composable
fun rememberRouter(begin: List<Route>): Router =
    rememberSaveable(saver = Router.Saver) { Router().apply { show(begin) } }
