package com.pantrixapp.raf.core.network

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.darwin.Darwin

internal actual val platformEngine: HttpClientEngineFactory<*> get() = Darwin
