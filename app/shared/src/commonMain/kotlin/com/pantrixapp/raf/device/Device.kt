package com.pantrixapp.raf.device

import androidx.compose.runtime.Composable

/** Whether the device counts the hours of a day to 24. */
@Composable
internal expect fun countsTo24Hours(): Boolean

/** Whether Pantrix's SDK measures here. On the desktop and in a browser it does nothing yet. */
internal expect val isMeasuredHere: Boolean

/** Does something the app's first window waits for, where there is something to do. */
internal expect fun beforeTheFirstWindow(work: suspend () -> Unit)

/** Where the backend of this computer is, seen from the platform. */
internal expect val developmentServer: String

/**
 * The address of the shop's server. DummyJSON stands in for it by the address alone,
 * `-Praf.server=https://dummyjson.com`: the paths and the shapes are the same.
 */
internal val serverAddress: String get() = BUILT_FOR_SERVER.ifEmpty { developmentServer }
