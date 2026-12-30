package com.pantrixapp.raf.di

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.pantrixapp.raf.core.network.HttpClients
import com.pantrixapp.raf.device.FirstPicture
import com.pantrixapp.raf.device.WhatIsMeasured
import com.pantrixapp.raf.domain.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Puts the app together, once, before its first page. Each platform's entry point calls it.
 *
 * @param platform What the platform adds: Android's own context.
 */
@OptIn(ExperimentalCoilApi::class)
fun startRaf(platform: KoinAppDeclaration = {}) {
    val koin = startKoin {
        platform()
        modules(deviceModule, shopModule, pagesModule, measuringModule)
    }.koin
    val scope = koin.get<CoroutineScope>()
    koin.get<WhatIsMeasured>().follow(scope)
    val picture = koin.get<FirstPicture>()
    koin.get<PreferencesRepository>().preferences
        .mapNotNull { it?.appearance }
        .distinctUntilChanged()
        .onEach(picture::tell)
        .launchIn(scope)
    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context).components { add(KtorNetworkFetcherFactory(HttpClients.photos())) }.build()
    }
}
