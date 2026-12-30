package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec

/** How large a [QuantityStepper] is. */
enum class StepperSize(internal val height: Dp, internal val button: Dp, internal val icon: Dp) {
    /** Beside a button of the page, and as high as it. */
    Large(height = 54.dp, button = 44.dp, icon = 20.dp),

    /** In a row. */
    Small(height = 36.dp, button = 36.dp, icon = 16.dp)
}

/**
 * One less, how many, one more.
 *
 * @param quantity How many there are now.
 * @param most The most there may be.
 * @param isMarked Whether the number is written in the colour of a warning, as it was changed by the shop.
 */
@Composable
fun QuantityStepper(
    quantity: Int,
    most: Int,
    onFewer: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    size: StepperSize = StepperSize.Large,
    isMarked: Boolean = false
) {
    val isLarge = size == StepperSize.Large
    val shape = if (isLarge) PantrixTheme.shapes.lg else PantrixTheme.shapes.sm
    Row(
        modifier = modifier
            .height(size.height)
            .background(PantrixTheme.colors.surface, shape)
            .border(1.dp, PantrixTheme.colors.border, shape)
            .padding(horizontal = if (isLarge) 1.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fewer = shopWords.current.oneLess
        val more = shopWords.current.oneMore
        Step(RafIcons.Minus, fewer, "fewer", onFewer, isEnabled = quantity > 1, size, shape)
        PantrixText(
            text = PantrixTheme.strings.number(quantity),
            modifier = Modifier.widthIn(min = 24.dp),
            style = if (isLarge) type.callout else type.strongBody.copy(fontWeight = FontWeight.Bold),
            color = if (isMarked) PantrixTheme.colors.warning.color else PantrixTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            tagKey = "quantity"
        )
        Step(RafIcons.Plus, more, "more", onMore, isEnabled = quantity < most, size, shape)
    }
}

@Composable
private fun Step(
    icon: ImageVector,
    label: String,
    tagKey: String,
    onClick: () -> Unit,
    isEnabled: Boolean,
    size: StepperSize,
    shape: Shape
) {
    PantrixIconButton(
        imageVector = icon,
        contentDescription = label,
        onClick = onClick,
        modifier = Modifier.laidOutAt(size.button),
        enabled = isEnabled,
        shape = shape,
        colors = ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textPrimary),
        style = IconButtonStyle(
            medium = IconButtonSizeStyle(size = size.button, iconSize = IconSizeSpec.Fixed(size.icon))
        ),
        tagKey = tagKey
    )
}
