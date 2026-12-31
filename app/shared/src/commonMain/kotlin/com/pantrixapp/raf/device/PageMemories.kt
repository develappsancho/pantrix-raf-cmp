package com.pantrixapp.raf.device

import androidx.lifecycle.SavedStateHandle
import com.pantrixapp.raf.core.common.mvi.PageMemory

/** Where the pages keep what they find again as the app is made anew. */
internal fun interface PageMemories {
    /**
     * @param page The page's address.
     * @param saved What the platform keeps of the page by itself.
     */
    fun of(page: String, saved: SavedStateHandle): PageMemory
}

/** With what else is saved of a page: Android gives it back, and forgets it as the page is closed. */
internal class SavedMemory(private val saved: SavedStateHandle) : PageMemory {
    override fun get(name: String): String? = saved[name]

    override fun set(name: String, value: String?) = saved.set(name, value)
}
