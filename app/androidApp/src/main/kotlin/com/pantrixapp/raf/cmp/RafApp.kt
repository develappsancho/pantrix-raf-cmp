package com.pantrixapp.raf.cmp

import android.app.Application
import android.content.Context
import com.pantrixapp.raf.core.analytics.MeasuringTarget
import com.pantrixapp.raf.di.startRaf
import org.koin.dsl.module

class RafApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startRaf(builtFor()) { modules(module { single<Context> { this@RafApp } }) }
    }

    /** The Pantrix server and the key of `local.properties`, or null for a build that has none. */
    private fun builtFor(): MeasuringTarget? {
        if (BuildConfig.PANTRIX_URL.isEmpty() || BuildConfig.PANTRIX_KEY.isEmpty()) return null
        return MeasuringTarget(BuildConfig.PANTRIX_URL, BuildConfig.PANTRIX_KEY)
    }
}
