package com.pantrixapp.raf.core.photo

import com.pantrixapp.raf.core.photo.c.raf_photo_sharpen
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
actual fun sharpenNothing() = raf_photo_sharpen(pixels = null, PIXELS)
