package com.pantrixapp.raf.core.network

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp

internal actual val platformEngine: HttpClientEngineFactory<*> get() = OkHttp
