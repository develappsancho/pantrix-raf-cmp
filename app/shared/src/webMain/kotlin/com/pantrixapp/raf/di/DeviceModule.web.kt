package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.photo.sharpenNothing
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import com.pantrixapp.raf.data.PlatformFaults
import com.pantrixapp.raf.device.BrowserFirstPicture
import com.pantrixapp.raf.device.BrowserLanguageKeeper
import com.pantrixapp.raf.device.BrowserMemories
import com.pantrixapp.raf.device.FirstPicture
import com.pantrixapp.raf.device.LanguageKeeper
import com.pantrixapp.raf.device.PageMemories
import com.pantrixapp.raf.device.beginAtDiscover
import com.pantrixapp.raf.shell.addressesOfStep
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection() }
    single<DocumentStore>(Copies) { SafeDocumentStore(KSafe(fileName = COPIES_FILE, config = RafsOwn)) }
    single<DocumentStore>(Own) { SafeDocumentStore(KSafe(fileName = OWN_FILE, config = RafsOwn)) }
    single<DocumentStore>(Secrets) {
        SafeDocumentStore(KSafe(fileName = SECRETS_FILE, config = RafsOwn), isSecret = true)
    }
    single<LanguageKeeper> { BrowserLanguageKeeper() }
    single<FirstPicture> { BrowserFirstPicture }
    // Before the first page: the step the browser is at has the open ones in it, until someone goes on.
    single<PageMemories>(createdAtStart = true) { BrowserMemories(addressesOfStep().orEmpty()) }
    single { PlatformFaults(beforeClosing = ::beginAtDiscover, touchForeignMemory = ::sharpenNothing) }
}
