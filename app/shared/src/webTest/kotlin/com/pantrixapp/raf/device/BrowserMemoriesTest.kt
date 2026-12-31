package com.pantrixapp.raf.device

import androidx.lifecycle.SavedStateHandle
import kotlinx.browser.sessionStorage
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BrowserMemoriesTest {
    /** The tab is loaded again each time, with these pages open. */
    private fun loaded(vararg open: String) = BrowserMemories(open.toList())

    private fun BrowserMemories.page(address: String) = of(address, SavedStateHandle())

    @BeforeTest
    fun nothing_is_kept_yet() = sessionStorage.clear()

    @Test
    fun a_page_that_is_still_open_finds_what_it_kept_and_one_that_is_opened_anew_does_not() {
        loaded().page(LIST).run {
            set("order", "dearest")
            set("most", "3000")
            set("most", null)
        }
        val tab = loaded(LIST)
        val page = tab.page(LIST)
        assertEquals("dearest", page["order"])
        assertNull(page["most"])
        assertNull(tab.page(LIST)["order"])
    }

    @Test
    fun what_a_page_kept_goes_with_it() {
        loaded().page(LIST)["order"] = "dearest"
        assertNull(loaded(OTHER).page(LIST)["order"], "it was not open any more")
        assertNull(loaded(LIST).page(LIST)["order"])
        val tab = loaded()
        val before = tab.page(LIST).apply { set("order", "name") }
        val now = tab.page(LIST).apply { set("order", "cheapest") }
        before.forget()
        assertEquals("cheapest", loaded(LIST).page(LIST)["order"], "it closes after the next one has opened")
        now.forget()
        assertNull(loaded(LIST).page(LIST)["order"])
    }

    @Test
    fun a_places_own_page_is_always_open_and_what_cannot_be_read_is_nothing() {
        loaded().page(SEARCH)["typed"] = "pan"
        assertEquals("pan", loaded().page(SEARCH)["typed"])
        sessionStorage.setItem("raf.page.$SEARCH", "pan")
        assertNull(loaded().page(SEARCH)["typed"])
    }

    private companion object {
        const val LIST = "#catalog?shelf=kitchen"
        const val OTHER = "#catalog"
        const val SEARCH = "#search"
    }
}
