package com.pantrixapp.raf.core.designsystem.shelf

import coil3.Bitmap

internal actual fun Bitmap.cutToWhatStands(): Bitmap {
    val pixels = IntArray(width * height)
    getPixels(pixels, 0, width, 0, 0, width, height)
    val room = standingRoom(width, height) { x, y -> pixels[y * width + x] ushr ALPHA_SHIFT } ?: return this
    return Bitmap.createBitmap(this, room.left, room.top, room.width, room.height)
}

private const val ALPHA_SHIFT = 24
