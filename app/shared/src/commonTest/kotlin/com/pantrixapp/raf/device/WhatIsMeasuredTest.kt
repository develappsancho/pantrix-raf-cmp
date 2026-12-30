package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.analytics.ConsentKeeping
import com.pantrixapp.raf.core.analytics.CustomerTracking
import com.pantrixapp.raf.core.analytics.KnownCustomer
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Customer
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.Preferences
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.SessionRepository
import com.pantrixapp.raf.domain.WatchCustomer
import com.pantrixapp.raf.domain.sampleCustomer
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class WhatIsMeasuredTest {
    private val told = mutableListOf<String>()
    private val set = MutableStateFlow<Preferences?>(null)
    private val customer = MutableStateFlow<Customer?>(null)
    private val language = MutableStateFlow(AppLanguage.English)

    private val measured = WhatIsMeasured(
        mock<PreferencesRepository> { every { preferences } returns set },
        WatchCustomer(mock<SessionRepository> { every { customers } returns customer }),
        mock<LanguageRepository> { every { changes } returns language },
        object : ConsentKeeping {
            override fun start() {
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
        }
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
}
