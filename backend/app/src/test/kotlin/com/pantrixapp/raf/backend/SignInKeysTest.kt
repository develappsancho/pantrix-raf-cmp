package com.pantrixapp.raf.backend

import com.pantrixapp.raf.backend.customer.Customer
import com.pantrixapp.raf.backend.customer.SignInKeys
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SignInKeysTest {
    private var now = Instant.parse("2026-12-31T10:00:00Z")
    private val clock = object : Clock() {
        override fun instant(): Instant = now

        override fun getZone() = ZoneOffset.UTC

        override fun withZone(zone: ZoneId) = this
    }
    private val mapper: JsonMapper = jacksonMapperBuilder().build()
    private val emily = Customer(1, "emilys", "e@example.test", "Emily", "Johnson", "female", "")

    @Test
    fun `a key is over with its time`() {
        val keys = SignInKeys(mapper, clock)
        val key = keys.make(emily, SignInKeys.Kind.Access, Duration.ofMinutes(1))
        assertEquals(1, keys.read(key, SignInKeys.Kind.Access))
        now += Duration.ofSeconds(60)
        assertNull(keys.read(key, SignInKeys.Kind.Access))
    }

    @Test
    fun `a key that was changed, or is another server's, opens nothing`() {
        val keys = SignInKeys(mapper, clock)
        val key = keys.make(emily, SignInKeys.Kind.Access, Duration.ofMinutes(1))
        val (head, _, signature) = key.split('.')
        val other = SignInKeys(mapper, clock).make(emily.copy(id = 2), SignInKeys.Kind.Access, Duration.ofMinutes(1))
        assertNull(keys.read("$head.${other.split('.')[1]}.$signature", SignInKeys.Kind.Access))
        assertNull(keys.read(other, SignInKeys.Kind.Access))
        assertNull(keys.read(key, SignInKeys.Kind.Refresh))
    }
}
