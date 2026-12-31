package com.pantrixapp.raf.device

import androidx.lifecycle.SavedStateHandle
import com.pantrixapp.raf.core.common.mvi.PageMemory
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.address
import kotlinx.browser.sessionStorage
import kotlinx.serialization.json.Json
import org.w3c.dom.get
import org.w3c.dom.set

/**
 * What the pages keep in the browser's tab, by their addresses: it is there as the tab is loaded again, and gone with
 * the tab.
 *
 * What was kept is given once, to the first page of its address since the tab was loaded: a page that is opened anew
 * begins anew.
 *
 * @param stillOpen The addresses of the pages that are open as the tab is loaded. What the others kept is thrown away.
 */
internal class BrowserMemories(stillOpen: List<String>) : PageMemories {
    private val kept = readKept(stillOpen + Place.entries.map { Route.Root(it).address })

    /** The page of each address that was opened last: one that is closed after it takes nothing of its away. */
    private val last = mutableMapOf<String, Memory>()

    override fun of(page: String, saved: SavedStateHandle): PageMemory =
        Memory(page, kept.remove(page).orEmpty()).also { last[page] = it }

    private inner class Memory(private val page: String, private var has: Map<String, String>) : PageMemory {
        override fun get(name: String): String? = has[name]

        override fun set(name: String, value: String?) {
            has = if (value == null) has - name else has + (name to value)
            if (last[page] === this) ifKept { sessionStorage[PREFIX + page] = Json.encodeToString(has) }
        }

        override fun forget() {
            if (last[page] === this) ifKept { sessionStorage.removeItem(PREFIX + page) }
        }
    }

    private companion object {
        const val PREFIX = "raf.page."

        fun readKept(pages: List<String>): MutableMap<String, Map<String, String>> {
            val kept = mutableMapOf<String, Map<String, String>>()
            val names = ifKept { List(sessionStorage.length) { sessionStorage.key(it) } }.orEmpty()
            names.filterNotNull().filter { it.startsWith(PREFIX) }.forEach { name ->
                val page = name.removePrefix(PREFIX)
                if (page in pages) {
                    // What another version of the app has written may not be read.
                    ifKept { Json.decodeFromString<Map<String, String>>(sessionStorage[name].orEmpty()) }
                        ?.let { kept[page] = it }
                } else {
                    ifKept { sessionStorage.removeItem(name) }
                }
            }
            return kept
        }
    }
}
