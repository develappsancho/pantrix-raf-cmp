package com.pantrixapp.raf.device

import app.cash.turbine.test
import com.pantrixapp.raf.core.analytics.ConsentKeeping
import com.pantrixapp.raf.core.analytics.CustomerTracking
import com.pantrixapp.raf.core.analytics.KnownCustomer
import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.MeasuringServer
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.ServerRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleCustomer
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WhatIsMeasuredTest {
    private val told = mutableListOf<String>()
    private val set = MutableStateFlow<Preferences?>(null)
    private val customer = MutableStateFlow<Customer?>(null)
    private val language = MutableStateFlow(AppLanguage.English)
    private var written: MeasuringServer? = null

    private val measured = WhatIsMeasured(
        mock<PreferencesRepository> { every { preferences } returns set },
        WatchCustomer(mock<SessionRepository> { every { customers } returns customer }),
        mock<LanguageRepository> { every { changes } returns language },
        object : ConsentKeeping {
            override suspend fun start() {
                told += "start"
            }

            override fun stop() {
                told += "stop"
            }
        },
        object : CustomerTracking {
            override fun signedIn(customer: KnownCustomer) {
                told += "${customer.id} ${customer.properties.values.joinToString(" ")}"
            }

            override fun signedOut() {
                told += "no one"
            }
        },
        targets()
    )

    private fun targets(builtFor: MeasuringTarget? = Demo, isMeasured: Boolean = true) = MeasuringTargets(
        builtFor,
        mock<ServerRepository> { everySuspend { current() } calls { written } },
        isMeasured
    )

    @Test
    fun `nothing is measured before the person says so and what is measured has an owner and no name`() = runTest {
        measured.follow(backgroundScope + UnconfinedTestDispatcher(testScheduler))
        assertEquals(listOf("no one"), told, "what is set is not read yet")
        set.value = Preferences()
        set.value = Preferences(allowsMeasuring = true)
        customer.value = sampleCustomer
        language.value = AppLanguage.Arabic
        customer.value = null
        set.value = Preferences()
        val expected = listOf(
            "no one",
            "stop",
            "start",
            "raf-emilys frequent en",
            "raf-emilys frequent ar",
            "no one",
            "stop"
        )
        assertEquals(expected, told)
    }

    @Test
    fun `an app that was allowed it before begins at once and another does not`() = runTest {
        set.value = Preferences()
        measured.begin()
        assertEquals(emptyList(), told)
        set.value = Preferences(allowsMeasuring = true)
        measured.begin()
        assertEquals(listOf("start"), told)
    }

    @Test
    fun `the person is asked once and only where there is something to allow`() = runTest {
        measured.isAsked.test {
            expectNoEvents()
            set.value = Preferences()
            assertTrue(awaitItem())
            set.value = Preferences().answered(allowsMeasuring = false)
            assertFalse(awaitItem())
        }
        assertNull(targets(builtFor = null).current(), "a build without a key")
        assertNull(targets(isMeasured = false).current(), "the desktop and the web")
    }

    @Test
    fun `a server that was written in the stockroom takes the place of the one the app was built for`() = runTest {
        assertEquals("https://demo.example", targets().current()?.address)
        written = MeasuringServer("https://own.example", "px_own")
        val own = targets().current()
        assertEquals(listOf("https://own.example", "px_own"), listOf(own?.address, own?.key))
    }

    private companion object {
        val Demo = MeasuringTarget("https://demo.example", "px_demo")
    }
}
