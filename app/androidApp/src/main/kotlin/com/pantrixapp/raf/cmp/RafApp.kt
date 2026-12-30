package com.pantrixapp.raf.cmp

import android.app.Application
import android.content.Context
import com.pantrixapp.raf.di.startRaf
import org.koin.dsl.module

class RafApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startRaf { modules(module { single<Context> { this@RafApp } }) }
    }
}
