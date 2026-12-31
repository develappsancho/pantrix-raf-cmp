package com.pantrixapp.raf.device

import androidx.compose.runtime.Composable

/** Whether the device counts the hours of a day to 24. */
@Composable
internal expect fun countsTo24Hours(): Boolean

/** Where the backend of this computer is, seen from the platform. */
internal expect val developmentServer: String

/**
 * The address of the shop's server. DummyJSON stands in for it by the address alone,
 * `-Praf.server=https://dummyjson.com`: the paths and the shapes are the same.
 */
internal val serverAddress: String get() = BUILT_FOR_SERVER.ifEmpty { developmentServer }
