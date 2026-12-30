package com.pantrixapp.raf.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Something that is read the first time it is asked for, and held from then on. */
internal class Once<Value : Any>(private val read: suspend () -> Value) {
    private val lock = Mutex()
    private var held: Value? = null

    suspend fun get(): Value = lock.withLock { held ?: read().also { held = it } }
}
