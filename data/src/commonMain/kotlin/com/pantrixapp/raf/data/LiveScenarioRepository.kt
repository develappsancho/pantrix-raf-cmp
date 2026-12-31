package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.core.storage.read
import com.pantrixapp.raf.core.storage.write
import com.pantrixapp.raf.domain.MeasuringServer
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ScenarioRepository
import com.pantrixapp.raf.domain.ServerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * What is set in the stockroom, with what the person has done in the app: it is still set as the app is opened again. A
 * change holds at once, for whoever set it goes where it happens next, and is kept after that.
 *
 * @param scope As long as the app: what is set is read in it once.
 */
internal class LiveScenarioRepository(private val store: DocumentStore, scope: CoroutineScope) : ScenarioRepository {
    private val held = MutableStateFlow<Set<Scenario>?>(null)
    private val lock = Mutex()

    override val scenarios: StateFlow<Set<Scenario>?> = held

    init {
        scope.launch { lock.withLock { if (held.value == null) held.value = read() } }
    }

    override suspend fun set(scenario: Scenario, isOn: Boolean) =
        change { if (isOn) it + scenario else it - scenario }

    override suspend fun clear() = change { emptySet() }

    private suspend fun change(change: (Set<Scenario>) -> Set<Scenario>) = withContext(NonCancellable) {
        lock.withLock {
            val next = change(held.value ?: read())
            held.value = next
            store.write(NAME, next.map { it.key })
        }
    }

    private suspend fun read(): Set<Scenario> {
        val keys = store.read<List<String>>(NAME).orEmpty()
        return Scenario.entries.filter { it.key in keys }.toSet()
    }

    private companion object {
        const val NAME = "scenarios"
    }
}

/** The server that was written, among the device's secrets: it has a key in it. */
internal class LiveServerRepository(private val secrets: DocumentStore) : ServerRepository {
    override suspend fun current(): MeasuringServer? =
        secrets.read<KeptServer>(NAME)?.let { MeasuringServer(it.address, it.key) }

    override suspend fun set(server: MeasuringServer?) {
        if (server == null) secrets.remove(NAME) else secrets.write(NAME, KeptServer(server.address, server.key))
    }

    private companion object {
        const val NAME = "server"
    }
}

/** It is no data class: one writes all it holds as it is put into words. */
@Serializable
private class KeptServer(val address: String, val key: String)
