package com.pantrixapp.raf.core.photo

/**
 * Sharpens a photo it was not given, in C: the memory it writes to is no one's, and the app closes. The scenario of a
 * native crash is this.
 */
expect fun sharpenNothing()

/** How many pixels it is told there are. */
internal const val PIXELS = 64
