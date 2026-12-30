package com.pantrixapp.raf.di

import org.koin.core.module.Module
import org.koin.core.qualifier.named

/** What each platform has a way of its own for: its connection, and where the app keeps things. */
internal expect val deviceModule: Module

/** Where the server's last answers are kept. */
internal val Copies = named("copies")

/** Where what the person did is kept. */
internal val Own = named("own")

/** The names of the two on the device. */
internal const val COPIES_FILE = "raf_copies"
internal const val OWN_FILE = "raf"
