package com.pantrixapp.raf.di

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.pantrixapp.raf.core.network.HttpClients
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Puts the app together, once, before its first page. Each platform's entry point calls it.
 *
 * @param platform What the platform adds: Android's own context.
 */
@OptIn(ExperimentalCoilApi::class)
fun startRaf(platform: KoinAppDeclaration = {}) {
    startKoin {
        platform()
        modules(deviceModule, shopModule, pagesModule, measuringModule)
    }
    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context).components { add(KtorNetworkFetcherFactory(HttpClients.photos())) }.build()
    }
}
