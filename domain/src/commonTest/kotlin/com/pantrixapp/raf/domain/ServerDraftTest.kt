package com.pantrixapp.raf.domain

import com.pantrixapp.raf.domain.ServerDraft.Fault
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ServerDraftTest {
    private val good = "https://pantrix.example"
    private val key = "px_sample01"

    @Test
    fun `a server is taken by its secure address and its SDK key alone`() {
        val drafts = listOf(
            ServerDraft(good, key) to emptySet(),
            ServerDraft(" $good ", " $key\n") to emptySet(),
            ServerDraft("HTTPS://pantrix.example:8443/events?a=b", key) to emptySet(),
            ServerDraft("http://pantrix.example", key) to setOf(Fault.AddressIsOpen),
            ServerDraft("pantrix.example", key) to setOf(Fault.AddressIsNone),
            ServerDraft("https://", key) to setOf(Fault.AddressIsNone),
            ServerDraft("https:// pantrix.example", key) to setOf(Fault.AddressIsNone),
            ServerDraft("ftp://pantrix.example", key) to setOf(Fault.AddressIsNone),
            ServerDraft(good, "pxu_sample01") to setOf(Fault.KeyIsForCI),
            ServerDraft(good, "px_") to setOf(Fault.KeyIsNone),
            ServerDraft() to setOf(Fault.AddressIsNone, Fault.KeyIsNone)
        )
        drafts.forEach { (draft, faults) ->
            assertEquals(faults, draft.faults, "$draft")
            assertEquals(if (faults.isEmpty()) key else null, draft.server?.key)
        }
    }

    @Test
    fun `a server is called by its name and its key is never put into words`() {
        assertEquals("pantrix.example", ServerDraft("$good:8443/events", key).server?.host)
        assertFalse(key in "${ServerDraft(good, key)}")
        assertFalse(key in "${ServerDraft(good, key).server}")
    }
}
