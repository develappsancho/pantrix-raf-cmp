package com.pantrixapp.raf.di

import android.content.Context
import com.pantrixapp.raf.core.network.Connection
import com.pantrixapp.raf.core.network.DeviceConnection
import com.pantrixapp.raf.core.photo.sharpenNothing
import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.SafeDocumentStore
import com.pantrixapp.raf.data.PlatformFaults
import com.pantrixapp.raf.device.AndroidFirstPicture
import com.pantrixapp.raf.device.AndroidLanguageKeeper
import com.pantrixapp.raf.device.FirstPicture
import com.pantrixapp.raf.device.LanguageKeeper
import com.pantrixapp.raf.device.PageMemories
import com.pantrixapp.raf.device.SavedMemory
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
    single<DocumentStore>(Secrets) {
        SafeDocumentStore(KSafe(get<Context>(), fileName = SECRETS_FILE), isSecret = true)
    }
    single<LanguageKeeper> { AndroidLanguageKeeper(get<Context>()) }
    single<FirstPicture> { AndroidFirstPicture(get<Context>()) }
    single { PageMemories { _, saved -> SavedMemory(saved) } }
    single { PlatformFaults(touchForeignMemory = ::sharpenNothing) }
}
