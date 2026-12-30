package com.pantrixapp.raf.core.storage

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeWriteMode
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/** Keeps values on the device by their name. */
interface DocumentStore {
    /** The value kept under a name, or null where there is none that can be read. */
    suspend fun <Value : Any> read(name: String, serializer: KSerializer<Value>): Value?

    suspend fun <Value : Any> write(name: String, value: Value, serializer: KSerializer<Value>)

    /** Forgets the value kept under a name, where there is one. */
    suspend fun remove(name: String)
}

suspend inline fun <reified Value : Any> DocumentStore.read(name: String): Value? = read(name, serializer<Value>())

suspend inline fun <reified Value : Any> DocumentStore.write(name: String, value: Value): Unit =
    write(name, value, serializer<Value>())

/**
 * Keeps each value as JSON in KSafe: a file of the app's own, and in a browser its local storage.
 *
 * A value that cannot be read counts as one that is not there, and one that cannot be written is left out: neither
 * stops a screen.
 *
 * @param isSecret Whether what is kept is encrypted, under a key of the platform's own: Android's Keystore, Apple's
 *   Keychain, the vault of a computer's system, and in a browser a key no script can take out. What is not is a copy,
 *   or something the person can put together again.
 */
class SafeDocumentStore(private val safe: KSafe, isSecret: Boolean = false) : DocumentStore {
    private val mode = if (isSecret) KSafeWriteMode.Encrypted() else KSafeWriteMode.Plain

    override suspend fun <Value : Any> read(name: String, serializer: KSerializer<Value>): Value? {
        val text = safe.get(name, "", String.serializer())
        return try {
            if (text.isEmpty()) null else json.decodeFromString(serializer, text)
        } catch (_: SerializationException) {
            null
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun <Value : Any> write(name: String, value: Value, serializer: KSerializer<Value>) {
        try {
            safe.put(name, json.encodeToString(serializer, value), String.serializer(), mode)
        } catch (_: Throwable) {
            // A full disk, a browser that keeps nothing: what could not be kept is asked for again.
            currentCoroutineContext().ensureActive()
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun remove(name: String) {
        try {
            safe.delete(name)
        } catch (_: Throwable) {
            currentCoroutineContext().ensureActive()
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
