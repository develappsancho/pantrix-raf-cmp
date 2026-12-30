package com.pantrixapp.raf.core.designsystem.shelf

import coil3.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.IRect
import org.jetbrains.skia.ImageInfo

internal actual fun Bitmap.cutToWhatStands(): Bitmap {
    // All the pixels at once: each question to Skia is a way out of Kotlin and back, and a browser's is a long one.
    val info = ImageInfo(width, height, ColorType.ALPHA_8, ColorAlphaType.PREMUL)
    val alphas = readPixels(info, dstRowBytes = width) ?: return this
    val room = standingRoom(width, height) { x, y -> alphas[y * width + x].toInt() and BYTE } ?: return this
    val part = Bitmap()
    if (!extractSubset(part, IRect.makeXYWH(room.left, room.top, room.width, room.height))) return this
    part.setImmutable()
    return part
}

private const val BYTE = 0xff
