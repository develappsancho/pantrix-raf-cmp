package com.pantrixapp.raf.device

import com.pantrixapp.raf.core.analytics.ConsentKeeping
import com.pantrixapp.raf.core.analytics.CustomerTracking
import com.pantrixapp.raf.core.analytics.KnownCustomer
import com.pantrixapp.raf.domain.LanguageRepository
import com.pantrixapp.raf.domain.PreferencesRepository
import com.pantrixapp.raf.domain.WatchCustomer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

/** Tells who measures what they may: whether they may at all, and whose it is. */
internal class WhatIsMeasured(
    private val preferences: PreferencesRepository,
    private val watchCustomer: WatchCustomer,
    private val languages: LanguageRepository,
    private val consent: ConsentKeeping,
    private val customers: CustomerTracking
) {
    /** Follows both for as long as the app runs. */
    fun follow(scope: CoroutineScope) {
        preferences.preferences
            .filterNotNull()
            .map { it.allowsMeasuring }
            .distinctUntilChanged()
            .onEach { isAllowed -> if (isAllowed) consent.start() else consent.stop() }
            .launchIn(scope)
        combine(watchCustomer(), languages.changes) { customer, language ->
            val username = customer?.username
            if (username == null) {
                null
            } else {
                KnownCustomer(username, customer.kind.name.lowercase(), language.tag)
            }
        }
            .distinctUntilChanged()
            .onEach { known -> if (known == null) customers.signedOut() else customers.signedIn(known) }
            .launchIn(scope)
    }
}
