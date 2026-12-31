package com.pantrixapp.raf.core.designsystem.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import com.pantrixapp.raf.core.designsystem.parts.AskAgain
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.domain.ProductPhoto
import com.pantrixui.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/** How large a product stands in its bay, as a share of the bay's height or of its width. */
sealed interface StandingSize {
    data class Height(val share: Float) : StandingSize

    data class Width(val share: Float) : StandingSize

    /** The size of the product itself, never so large that it reaches what is over it or the bay's sides. */
    fun resolve(aspect: Float, room: Size, under: Float): Size {
        val wanted = when (this) {
            is Height -> room.height * share
            is Width -> room.width * share / aspect
        }
        val height = minOf(wanted, room.height - under, room.width * WIDEST / aspect).coerceAtLeast(0f)
        return Size(height * aspect, height)
    }

    private companion object {
        const val WIDEST = 0.92f
    }
}

/** Where the products' pictures come from. */
enum class PhotoSource {
    /** The shop's server, or the copy kept on the device. */
    Server,

    /** A shape in the product's form, for a test or a preview: the pictures are not the project's to carry. */
    Drawn
}

val LocalProductPhotos = staticCompositionLocalOf { PhotoSource.Server }

/**
 * A product's picture, standing at the foot of the room it is given: its lower edge is the product's foot, and not that
 * of the picture's empty room. What it is, is said by what it stands in.
 *
 * @param photo The picture.
 * @param middle Where the product's middle is, as a share of the room's width from its start.
 * @param size The size of the product in the room. Its shadow reaches further to the sides.
 */
@Composable
fun StandingProduct(
    photo: ProductPhoto,
    modifier: Modifier = Modifier,
    middle: Float = 0.5f,
    size: Density.(room: Size) -> Size
) {
    val source = LocalProductPhotos.current
    val room = when (source) {
        PhotoSource.Server -> SHADOW_ROOM
        PhotoSource.Drawn -> 1
    }
    Layout(
        content = {
            when (source) {
                PhotoSource.Server -> ServerPhoto(photo)
                PhotoSource.Drawn -> DrawnPhoto()
            }
        },
        modifier = modifier.clearAndSetSemantics {}
    ) { measurables, constraints ->
        val stood = size(Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()))
        val picture = measurables.single().measure(
            Constraints.fixed((stood.width * room).roundToInt(), stood.height.roundToInt())
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            picture.placeRelative(
                x = (constraints.maxWidth * middle - picture.width / 2f).roundToInt(),
                y = constraints.maxHeight - picture.height
            )
        }
    }
}

/** [StandingProduct] in one of a bay's sizes, under what is written at the bay's top. */
@Composable
internal fun StandingProduct(photo: ProductPhoto, size: StandingSize, under: Dp, modifier: Modifier = Modifier) {
    StandingProduct(photo, modifier) { room -> size.resolve(photo.aspect, room, under.toPx()) }
}

@Composable
private fun ServerPhoto(photo: ProductPhoto) {
    val context = LocalPlatformContext.current
    val fade = PantrixTheme.motion.normal
    val request = remember(context, photo, fade) {
        ImageRequest.Builder(context)
            .data(photo.large)
            // Whole, since most of it is cut away: what is left is still as sharp as the screen.
            .size(coil3.size.Size.ORIGINAL)
            .transformations(StandingPhoto)
            .crossfade(fade)
            .build()
    }
    var missed by remember(request) { mutableIntStateOf(0) }
    var asked by remember(request) { mutableIntStateOf(0) }
    AskAgain(missed) { asked++ }
    // Each time it is a picture of its own: Coil asks for the same one no second time.
    key(asked) {
        AsyncImage(
            model = request,
            contentDescription = null,
            onSuccess = { missed = 0 },
            onError = { missed++ },
            alignment = Alignment.BottomCenter,
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun DrawnPhoto() {
    val head =
        RoundedCornerShape(topStartPercent = HEAD, topEndPercent = HEAD, bottomEndPercent = 0, bottomStartPercent = 0)
    Box(Modifier.background(PantrixTheme.raf.onBay.copy(alpha = 0.78f), head))
}

/** How many times wider than the product its picture may be, with the shadow at its sides. */
private const val SHADOW_ROOM = 4
private const val HEAD = 33
