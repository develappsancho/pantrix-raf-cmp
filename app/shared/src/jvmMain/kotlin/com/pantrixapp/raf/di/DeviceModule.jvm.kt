package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.photo.sharpenNothing
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import com.pantrixapp.raf.data.PlatformFaults
import com.pantrixapp.raf.device.DesktopLanguageKeeper
import com.pantrixapp.raf.device.FirstPicture
import com.pantrixapp.raf.device.LanguageKeeper
import com.pantrixapp.raf.device.PageMemories
import com.pantrixapp.raf.device.SavedMemory
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection() }
    single<DocumentStore>(Copies) { SafeDocumentStore(keep(COPIES_FILE)) }
    single<DocumentStore>(Own) { SafeDocumentStore(keep(OWN_FILE)) }
    single<DocumentStore>(Secrets) {
        SafeDocumentStore(keep(SECRETS_FILE), isSecret = true)
    }
    single<LanguageKeeper> { DesktopLanguageKeeper(keep(DEVICE_FILE)) }
    // The window opens with the app's first moment in it.
    single { FirstPicture {} }
    single { PageMemories { _, saved -> SavedMemory(saved) } }
    single { PlatformFaults(touchForeignMemory = ::sharpenNothing) }
}

/** What is set for the device, and read before the app draws anything. */
private const val DEVICE_FILE = "raf_device"

private fun keep(name: String) = KSafe(fileName = name, config = RafsOwn, baseDir = folder)

/**
 * Raf's folder, where a computer's system has the apps keep their things. KSafe shuts it to every other user, so it is
 * Raf's alone, and makes one in it by the name of [RafsOwn].
 */
private val folder: File by lazy {
    val home = System.getProperty("user.home")
    val system = System.getProperty("os.name").lowercase()
    val parent = when {
        system.startsWith("mac") -> "$home/Library/Application Support"
        system.startsWith("windows") -> System.getenv("LOCALAPPDATA") ?: "$home/AppData/Local"
        else -> System.getenv("XDG_DATA_HOME") ?: "$home/.local/share"
    }
    File(parent, "Raf CMP").apply { mkdirs() }
}
