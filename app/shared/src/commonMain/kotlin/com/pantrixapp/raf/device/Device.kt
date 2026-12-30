package com.pantrixapp.raf.device

/** The language the device is set to, as `tr-TR`. */
internal expect fun deviceLanguageTag(): String

/** Where the backend of this computer is, seen from the platform. */
internal expect val developmentServer: String

/**
 * The address of the shop's server. DummyJSON stands in for it by the address alone,
 * `-Praf.server=https://dummyjson.com`: the paths and the shapes are the same.
 */
internal val serverAddress: String get() = BUILT_FOR_SERVER.ifEmpty { developmentServer }
