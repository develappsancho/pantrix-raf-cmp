package com.pantrixapp.raf.core.common.mvi

/**
 * What a page finds again as the app is made anew: after Android ended it behind another one, and after a browser
 * loaded its page again. It is as long as the page is open.
 */
interface PageMemory {
    operator fun get(name: String): String?

    /** @param value What is kept, or null to keep nothing by this name. */
    operator fun set(name: String, value: String?)

    /** Called as the page is closed. */
    fun forget() = Unit

    /** Remembers for as long as it is held, and no longer: for a test and a preview. */
    class Short(private val kept: MutableMap<String, String> = mutableMapOf()) : PageMemory {
        override fun get(name: String): String? = kept[name]

        override fun set(name: String, value: String?) {
            if (value == null) kept.remove(name) else kept[name] = value
        }

        override fun forget() = kept.clear()
    }
}
