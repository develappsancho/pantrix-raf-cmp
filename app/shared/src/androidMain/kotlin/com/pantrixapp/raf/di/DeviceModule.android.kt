package com.pantrixapp.raf.di

import android.content.Context
import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val deviceModule: Module = module {
    single<Connection> { DeviceConnection(get<Context>()) }
    // Android may empty the cache.
    single<DocumentStore>(Copies) {
        val context = get<Context>()
        SafeDocumentStore(KSafe(context, fileName = COPIES_FILE, baseDir = context.cacheDir))
    }
    single<DocumentStore>(Own) { SafeDocumentStore(KSafe(get<Context>(), fileName = OWN_FILE)) }
}
