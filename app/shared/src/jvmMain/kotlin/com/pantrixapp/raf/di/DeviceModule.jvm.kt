package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection() }
    single<DocumentStore>(Copies) { SafeDocumentStore(KSafe(fileName = COPIES_FILE, baseDir = folder)) }
    single<DocumentStore>(Own) { SafeDocumentStore(KSafe(fileName = OWN_FILE, baseDir = folder)) }
}

/** Where a computer's system has the apps keep their things. */
private val folder: File by lazy {
    val home = System.getProperty("user.home")
    val system = System.getProperty("os.name").lowercase()
    val parent = when {
        system.startsWith("mac") -> "$home/Library/Application Support"
        system.startsWith("windows") -> System.getenv("LOCALAPPDATA") ?: "$home/AppData/Local"
        else -> System.getenv("XDG_DATA_HOME") ?: "$home/.local/share"
    }
    File(parent, "com.pantrixapp.raf.cmp").apply { mkdirs() }
}
