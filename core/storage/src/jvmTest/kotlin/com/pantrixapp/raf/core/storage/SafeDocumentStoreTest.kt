package com.pantrixapp.raf.core.storage

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeWriteMode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SafeDocumentStoreTest {
    private val folder: File = createTempDirectory("raf").toFile()
    private val numbers = ListSerializer(Int.serializer())
    private val safe = KSafe(fileName = "raf_test", baseDir = folder)
    private val store = SafeDocumentStore(safe)

    @AfterTest
    fun leave() {
        safe.close()
        folder.deleteRecursively()
    }

    @Test
    fun `what is kept is read again, and the last of it alone`() = runTest {
        assertNull(store.read("numbers", numbers))
        store.write("numbers", listOf(1, 2), numbers)
        store.write("numbers", listOf(3), numbers)
        assertEquals(listOf(3), store.read("numbers", numbers))
        assertNull(store.read("others", numbers))
    }

    @Test
    fun `what cannot be read counts as not there`() = runTest {
        safe.put("numbers", "[1, tw", String.serializer(), KSafeWriteMode.Plain)
        assertNull(store.read("numbers", numbers))
        store.write("numbers", listOf(4), numbers)
        assertEquals(listOf(4), store.read("numbers", numbers))
    }
}
