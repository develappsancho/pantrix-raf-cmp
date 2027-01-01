package com.pantrixapp.raf.di

import eu.anifantakis.lib.ksafe.KSafeConfig
import org.koin.core.module.Module
import org.koin.core.qualifier.named

/** What each platform has a way of its own for: its connection, where the app keeps things, and its language. */
internal expect val deviceModule: Module

/** Where the server's last answers are kept. */
internal val Copies = named("copies")

/** Where what the person did is kept. */
internal val Own = named("own")

/** Where the keys of a sign-in are kept, encrypted. */
internal val Secrets = named("secrets")

/** Their names on the device. */
internal const val COPIES_FILE = "raf_copies"
internal const val OWN_FILE = "raf"
internal const val SECRETS_FILE = "raf_secrets"

/** Whose the files and their keys are, where a computer's vault is one for all of its apps. */
internal val RafsOwn = KSafeConfig(appNamespace = APP_ID)

/** What the app is called among the others of a device, the same on every platform. */
internal const val APP_ID = "com.pantrixapp.raf.cmp"
