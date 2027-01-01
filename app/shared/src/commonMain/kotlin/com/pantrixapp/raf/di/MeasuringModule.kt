package com.pantrixapp.raf.di

import com.pantrixapp.raf.core.analytics.ConsentKeeping
import com.pantrixapp.raf.core.analytics.CrashReporting
import com.pantrixapp.raf.core.analytics.CustomerTracking
import com.pantrixapp.raf.core.analytics.EventTracking
import com.pantrixapp.raf.core.analytics.FailureTracking
import com.pantrixapp.raf.core.analytics.MeasuredApp
import com.pantrixapp.raf.core.analytics.Measuring
import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.core.analytics.NoMeasuring
import com.pantrixapp.raf.core.analytics.PantrixMeasuring
import com.pantrixapp.raf.core.analytics.PressTracking
import com.pantrixapp.raf.core.analytics.ScreenTracking
import com.pantrixapp.raf.device.BUILT_NUMBER
import com.pantrixapp.raf.device.BUILT_VERSION
import com.pantrixapp.raf.device.MeasuringTargets
import com.pantrixapp.raf.device.Presses
import com.pantrixapp.raf.device.WhatIsMeasured
import com.pantrixapp.raf.device.isMeasuredHere
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Who measures: Pantrix's SDK, or no one where it does not measure yet.
 *
 * @param target The Pantrix server the app was built for, or null for a build that has no key.
 */
internal fun measuringModule(target: MeasuringTarget?) = module {
    single { MeasuringTargets(target, get()) }
    single<Measuring> {
        val targets = get<MeasuringTargets>()
        val app = MeasuredApp(APP_ID, BUILT_VERSION, BUILT_NUMBER)
        if (isMeasuredHere) PantrixMeasuring(app, targets::current) else NoMeasuring
    } binds arrayOf(
        EventTracking::class,
        FailureTracking::class,
        CustomerTracking::class,
        CrashReporting::class,
        ConsentKeeping::class,
        ScreenTracking::class,
        PressTracking::class
    )
    single { Presses(get()) }
    single { WhatIsMeasured(get(), get(), get(), get(), get(), get()) }
}
