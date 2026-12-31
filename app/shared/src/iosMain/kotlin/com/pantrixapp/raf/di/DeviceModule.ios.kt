package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.photo.sharpenNothing
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import com.pantrixapp.raf.data.PlatformFaults
import com.pantrixapp.raf.device.FirstPicture
import com.pantrixapp.raf.device.IosLanguageKeeper
import com.pantrixapp.raf.device.LanguageKeeper
import com.pantrixapp.raf.device.PageMemories
import com.pantrixapp.raf.device.SavedMemory
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection() }
    single<DocumentStore>(Copies) { SafeDocumentStore(KSafe(fileName = COPIES_FILE)) }
    single<DocumentStore>(Own) { SafeDocumentStore(KSafe(fileName = OWN_FILE)) }
    single<DocumentStore>(Secrets) { SafeDocumentStore(KSafe(fileName = SECRETS_FILE), isSecret = true) }
    single<LanguageKeeper> { IosLanguageKeeper() }
    // iOS draws one that is as the device is.
    single { FirstPicture {} }
    single { PageMemories { _, saved -> SavedMemory(saved) } }
    single { PlatformFaults(touchForeignMemory = ::sharpenNothing) }
}
