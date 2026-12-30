package com.pantrixapp.raf.core.designsystem.shelf

import androidx.compose.ui.unit.IntRect
import coil3.Bitmap
import coil3.size.Size
import coil3.transform.Transformation

/**
 * Cuts the empty room round a product away, so that it can stand on something.
 *
 * The server's pictures are square, with the product anywhere in them and a soft shadow beside it. What is kept is the
 * product from its top to its foot, and its shadow at the sides.
 */
internal object StandingPhoto : Transformation() {
    override val cacheKey: String = "com.pantrixapp.raf.standing-photo.1"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap = input.cutToWhatStands()
}

/** The part of the picture that [standingRoom] finds, or the whole of one that shows nothing. */
internal expect fun Bitmap.cutToWhatStands(): Bitmap

/**
 * The product and its shadow in a picture, or null where the picture shows nothing.
 *
 * @param alphaAt How much is seen of a pixel, from 0 to 255.
 */
internal inline fun standingRoom(width: Int, height: Int, alphaAt: (x: Int, y: Int) -> Int): IntRect? {
    // A quarter of a large picture in each direction is enough to find an edge in.
    val step = maxOf(1, maxOf(width, height) / LOOKED_AT)
    var left = width
    var right = -1
    var top = height
    var foot = -1
    for (y in 0 until height step step) {
        for (x in 0 until width step step) {
            val alpha = alphaAt(x, y)
            // Anything that is seen counts at the sides, and only what is solid at the top and at the foot.
            if (alpha > SEEN) {
                left = minOf(left, x)
                right = maxOf(right, x)
            }
            if (alpha > SOLID) {
                top = minOf(top, y)
                foot = maxOf(foot, y)
            }
        }
    }
    if (foot < 0) return null
    return IntRect(left, top, minOf(right + step, width), minOf(foot + step, height))
}

private const val LOOKED_AT = 250
private const val SEEN = 4
private const val SOLID = 200
