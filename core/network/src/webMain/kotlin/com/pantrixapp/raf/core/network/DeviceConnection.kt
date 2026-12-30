package com.pantrixapp.raf.core.network

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

/** The connection as the browser knows it. */
class DeviceConnection : Connection {
    override fun isUp(): Boolean = isOnline()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun isOnline(): Boolean = js("window.navigator.onLine")
