package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.LightUnderStatusBar
import com.pantrixapp.raf.core.designsystem.parts.SquareButton
import com.pantrixapp.raf.core.designsystem.shelf.StandingProduct
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.overlay.modal.PantrixModal
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.round

/** The product's picture over the whole window, to look at up close: with two fingers, a double tap or the buttons. */
@Composable
internal fun ProductPhotoScreen(product: Product?, visible: Boolean, onClose: () -> Unit) {
    if (product == null) return
    PantrixModal(
        visible = visible,
        onDismissRequest = onClose,
        margin = PaddingValues(),
        paneTitle = product.name,
        scrimColor = PantrixTheme.raf[product.tone],
        tagKey = "photo"
    ) {
        ProductPhoto(product, onClose)
    }
}

/** What the picture's page holds, on the colour of the product's bay. */
@Composable
internal fun ProductPhoto(product: Product, onClose: () -> Unit) {
    LightUnderStatusBar(isUnder = true)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val room = with(LocalDensity.current) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val duration = PantrixTheme.motion.normal
        val scope = rememberCoroutineScope()
        val zoom = remember(room, scope, duration) { Zoom(room, scope, duration) }
        val height: Dp = minOf(maxHeight * 0.68f, maxWidth * 0.86f / product.photo.aspect)
        StandingProduct(
            product.photo,
            Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = zoom.scale.value
                    scaleY = zoom.scale.value
                    translationX = zoom.shift.value.x
                    translationY = zoom.shift.value.y
                }
                .size(height * product.photo.aspect, height)
        ) { it }
        // What takes the fingers is the whole room, and stays where it is as the picture grows.
        Box(
            Modifier.fillMaxSize()
                .semantics {
                    contentDescription = product.name
                    role = Role.Image
                }
                .pointerInput(zoom) { detectTransformGestures { _, pan, by, _ -> zoom.pinch(by, pan) } }
                .pointerInput(zoom) { detectTapGestures(onDoubleTap = { zoom.toggle() }) }
        )
        Row(
            Modifier.fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = PantrixTheme.spacing.xl, vertical = PantrixTheme.spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(product.name, Modifier.weight(1f), style = type.callout, color = PantrixTheme.raf.onBay)
            SquareButton(RafIcons.Close, productWords.current.close, onClose, tagKey = "close")
        }
        ZoomButtons(
            zoom,
            Modifier.align(Alignment.BottomCenter).padding(bottom = PantrixTheme.spacing.sm)
        )
    }
}

@Composable
private fun ZoomButtons(zoom: Zoom, modifier: Modifier) {
    val shape = RoundedCornerShape(15.dp)
    val scale = zoom.scale.value
    Row(
        modifier
            .height(48.dp)
            .background(PantrixTheme.colors.surface, shape)
            .border(1.dp, PantrixTheme.colors.border, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ZoomButton(RafIcons.Minus, productWords.current.further, "zoom_out", scale > Zoom.LEAST) {
            zoom.step(-1)
        }
        PantrixText(
            "${PantrixTheme.strings.decimal(scale, fractionDigits = 1)}×",
            Modifier.widthIn(min = 52.dp),
            style = type.callout,
            color = PantrixTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            tagKey = "zoom"
        )
        ZoomButton(RafIcons.Plus, productWords.current.closer, "zoom_in", scale < Zoom.MOST) {
            zoom.step(1)
        }
    }
}

@Composable
private fun ZoomButton(icon: ImageVector, label: String, tagKey: String, isEnabled: Boolean, onClick: () -> Unit) {
    PantrixIconButton(
        imageVector = icon,
        contentDescription = label,
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textPrimary),
        style = IconButtonStyle(medium = IconButtonSizeStyle(iconSize = IconSizeSpec.Fixed(20.dp))),
        tagKey = tagKey
    )
}

/** How close the picture is looked at, and where. It never leaves the room for good. */
@Stable
internal class Zoom(private val room: Size, private val scope: CoroutineScope, private val duration: Int) {
    val scale = Animatable(LEAST)
    val shift = Animatable(Offset.Zero, Offset.VectorConverter)

    fun pinch(by: Float, pan: Offset) {
        val next = (scale.value * by).coerceIn(LEAST, MOST)
        scope.launch {
            scale.snapTo(next)
            shift.snapTo(within(shift.value + pan, next))
        }
    }

    /** Goes one step closer or further away, to a whole number. */
    fun step(by: Int) = goTo(round(scale.value) + by)

    fun toggle() = goTo(if (scale.value > LEAST) LEAST else TAPPED)

    private fun goTo(wanted: Float) {
        val next = wanted.coerceIn(LEAST, MOST)
        scope.launch { scale.animateTo(next, tween(duration)) }
        scope.launch { shift.animateTo(within(shift.value, next), tween(duration)) }
    }

    private fun within(shift: Offset, scale: Float): Offset {
        val across = room.width * (scale - 1) / 2
        val down = room.height * (scale - 1) / 2
        return Offset(shift.x.coerceIn(-across, across), shift.y.coerceIn(-down, down))
    }

    companion object {
        const val LEAST = 1f
        const val MOST = 4f
        private const val TAPPED = 2f
    }
}
