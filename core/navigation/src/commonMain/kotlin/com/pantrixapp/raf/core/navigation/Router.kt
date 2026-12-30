package com.pantrixapp.raf.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pantrixapp.raf.domain.ProductId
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
    private val looked = mutableStateMapOf<Route.Catalog, ProductId>()

    /** The product of each list that was looked at last. */
    val lookedAt: Map<Route.Catalog, ProductId> get() = looked

    /** Whether someone went to the search to type, and the field has not taken the keyboard for it yet. */
    var isAskedToType: Boolean by mutableStateOf(false)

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

    /** Goes to the search, at its first page, to type. */
    fun search() {
        opened.remove(Place.Search)
        place = Place.Search
        isAskedToType = true
    }

    /**
     * Looks at a product of a list.
     *
     * @param isBeside Whether it stands beside the list. Where there is no room for both it has a page of its own.
     */
    fun lookAt(id: ProductId, list: Route.Catalog, isBeside: Boolean) {
        looked[list] = id
        if (!isBeside) open(Route.Product(id.number))
    }

    /**
     * Takes the product that is looked at from its page to its place beside the list, as the window gets room for both,
     * and back to a page of its own. It is the same product as a folding phone is opened and closed.
     */
    fun moveProducts(isBeside: Boolean) = Place.entries.forEach { place ->
        val pages = opened[place].orEmpty()
        val top = pages.lastOrNull()
        if (isBeside) {
            val list = pages.dropLast(1).lastOrNull()
            if (top is Route.Product && list is Route.Catalog) {
                looked[list] = top.id
                opened[place] = pages.dropLast(1)
            }
        } else if (top is Route.Catalog) {
            looked[top]?.let { opened[place] = pages + Route.Product(it.number) }
        }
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
    private data class Kept(val place: Place, val pages: Map<Place, List<Route>>, val looked: List<Looked>)

    @Serializable
    private data class Looked(val list: Route.Catalog, val product: Int)

    companion object {
        /** Keeps where the person is while Android makes the app again. */
        val Saver: Saver<Router, String> = Saver(
            save = { router ->
                val looked = router.looked.map { (list, product) -> Looked(list, product.number) }
                Json.encodeToString(Kept(router.place, router.opened.toMap(), looked))
            },
            restore = { text ->
                val kept = Json.decodeFromString<Kept>(text)
                Router(kept.place, kept.pages).apply {
                    kept.looked.forEach { looked[it.list] = ProductId(it.product) }
                }
            }
        )
    }
}

/** @param begin The trail the app begins with. */
@Composable
fun rememberRouter(begin: List<Route>): Router =
    rememberSaveable(saver = Router.Saver) { Router().apply { show(begin) } }
