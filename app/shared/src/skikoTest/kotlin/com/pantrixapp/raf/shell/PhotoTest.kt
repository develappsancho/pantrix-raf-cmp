package com.pantrixapp.raf.shell

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.decode.DataSource
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult
import coil3.request.SuccessResult
import com.pantrixapp.raf.core.designsystem.shelf.LocalProductPhotos
import com.pantrixapp.raf.core.designsystem.shelf.PhotoSource
import com.pantrixapp.raf.core.designsystem.shelf.StandingProduct
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.sampleProduct
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class, DelicateCoilApi::class)
class PhotoTest {
    /** A server that is away until it is said to be there. */
    private class Shelf : Interceptor {
        var isThere = false
        var asked = 0

        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            asked++
            return if (isThere) {
                SuccessResult(ColorImage(), chain.request, DataSource.NETWORK)
            } else {
                ErrorResult(null, chain.request, IOException("There is no connection"))
            }
        }
    }

    private val shelf = Shelf()

    @Test
    fun a_photo_that_did_not_come_is_asked_for_again_less_and_less_often_until_it_comes() = screenTest(
        content = {
            SingletonImageLoader.setUnsafe(
                ImageLoader.Builder(PlatformContext.INSTANCE).components { add(shelf) }.build()
            )
            CompositionLocalProvider(LocalProductPhotos provides PhotoSource.Server) {
                StandingProduct(sampleProduct().photo, Modifier.size(100.dp)) { Size(50f, 80f) }
            }
        }
    ) {
        // A second is over by now.
        assertEquals(1, shelf.asked)
        mainClock.advanceTimeBy(3_000)
        waitForIdle()
        assertEquals(2, shelf.asked)
        mainClock.advanceTimeBy(4_000)
        waitForIdle()
        assertEquals(2, shelf.asked)
        shelf.isThere = true
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertEquals(3, shelf.asked)
        // As long as the next wait would be. A browser stands still while it goes through the moments.
        mainClock.advanceTimeBy(13_000)
        waitForIdle()
        assertEquals(3, shelf.asked, "it is here")
        SingletonImageLoader.reset()
    }
}
