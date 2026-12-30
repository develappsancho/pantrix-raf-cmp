package com.pantrixapp.raf.data

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Something each customer has one of on this device, and a guest too.
 *
 * @property owner The customer whose it is, or null for a guest.
 */
internal data class Owned<out Value>(val owner: Int?, val value: Value)

/**
 * Something the device keeps, read once as it is first needed and written with every change. Changes go one after
 * another, and one that has begun is finished, whoever asked for it.
 *
 * @param read What was kept, or what there is where nothing was.
 * @param write Keeps it.
 */
internal class Kept<Value : Any>(
    private val read: suspend () -> Value,
    private val write: suspend (Value) -> Unit
) {
    private val held = MutableStateFlow<Value?>(null)
    private val lock = Mutex()

    /** The value as it is, and again each time it changes. */
    val values: Flow<Value> = flow {
        now()
        emitAll(held.filterNotNull())
    }

    suspend fun now(): Value = lock.withLock { current() }

    /** @return What the change said of itself. */
    suspend fun <Answer> change(change: suspend (Value) -> Pair<Value, Answer>): Answer = withContext(NonCancellable) {
        lock.withLock {
            val before = current()
            val (after, answer) = change(before)
            if (after != before) {
                held.value = after
                write(after)
            }
            answer
        }
    }

    private suspend fun current(): Value = held.value ?: read().also { held.value = it }
}
