package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.analytics.ConsentKeeping
import com.pantrixapp.raf.core.analytics.CrashReporting
import com.pantrixapp.raf.core.analytics.CustomerTracking
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.NoMeasuring
import com.pantrixapp.raf.device.WhatIsMeasured
import org.koin.dsl.binds
import org.koin.dsl.module

/** Nothing is measured until Pantrix's Kotlin Multiplatform SDK is out: it then stands here, and no screen changes. */
internal val measuringModule = module {
    single { NoMeasuring } binds arrayOf(
        EventTracking::class,
        FailureTracking::class,
        CustomerTracking::class,
        CrashReporting::class,
        ConsentKeeping::class
    )
    factory { WhatIsMeasured(get(), get(), get(), get(), get()) }
}
