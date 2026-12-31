package com.pantrixapp.raf.data

import com.pantrixapp.raf.core.storage.DocumentStore
import com.pantrixapp.raf.domain.Address
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/** What a device keeps, in memory. */
internal class MemoryStore : DocumentStore {
    val kept = mutableMapOf<String, String>()

    override suspend fun <Value : Any> read(name: String, serializer: KSerializer<Value>): Value? =
        kept[name]?.let { Json.decodeFromString(serializer, it) }

    override suspend fun <Value : Any> write(name: String, value: Value, serializer: KSerializer<Value>) {
        kept[name] = Json.encodeToString(serializer, value)
    }

    override suspend fun remove(name: String) {
        kept.remove(name)
    }
}

/** An address a person wrote: it is in no other words than theirs. */
internal val Written = Address("mine", Address.Kind.Other, "Yazlık", "Örnek Sokak 3")

/** What the tests have in the place of `shop.json`. */
internal const val SAMPLES = """
{"addresses":[
{"id":"home","kind":"home","name":{"en":"Sample home","tr":"Örnek ev"},"line":{"en":"12 Plane Street","tr":"Çınar Sokak 12"}},
{"id":"work","kind":"work","name":{"en":"Sample work","tr":"Örnek iş"},"line":{"en":"40 Mill Road","tr":"Değirmen Caddesi 40"}}],
"cards":[{"id":"1200","lastFour":"1200","expiry":"0829","tone":"butter"}],
"customers":[{"id":1,"name":"Emily Johnson","kind":"frequent","tone":"sage","orders":[
{"daysAgo":9,"address":"work","lines":[{"id":71,"cents":3999,"quantity":2}]},
{"daysAgo":1,"address":"home","lastFour":"1200","lines":[{"id":47,"cents":4999,"quantity":1}]}]},
{"id":3,"name":"Sophia Brown","kind":"leaver","tone":"coral","cart":[{"id":52,"cents":2999,"quantity":3}]}]}"""
