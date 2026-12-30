package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection() }
    single<DocumentStore>(Copies) { SafeDocumentStore(KSafe(fileName = COPIES_FILE)) }
    single<DocumentStore>(Own) { SafeDocumentStore(KSafe(fileName = OWN_FILE)) }
}
