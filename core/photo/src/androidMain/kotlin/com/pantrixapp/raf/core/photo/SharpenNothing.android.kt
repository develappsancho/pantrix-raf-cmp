package com.pantrixapp.raf.core.photo

import java.nio.ByteBuffer

actual fun sharpenNothing() = RafPhoto.sharpen(pixels = null, PIXELS)

/** `raf_photo_jni.c`, which the app brings along. */
internal object RafPhoto {
    init {
        System.loadLibrary("raf_photo")
    }

    /**
     * Sharpens the pixels of a photo in place. It does not look whether it was given any.
     *
     * @param pixels A direct buffer. Without one the app closes.
     */
    external fun sharpen(pixels: ByteBuffer?, count: Int)
}
