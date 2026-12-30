package com.pantrixapp.raf.feature.checkout.pages.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.laidOutAtHeight
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.shape.ShapeRole

/** The checkout's three steps. */
internal enum class CheckoutStep {
    Address,
    Card,
    Done;

    val title: String
        @Composable
        @ReadOnlyComposable
        get() = when (this) {
            Address -> checkoutWords.current.stepAddress
            Card -> checkoutWords.current.stepCard
            Done -> checkoutWords.current.stepDone
        }
}

/**
 * The checkout's three steps, and where the person is among them. Pantrix UI has no such part, so Raf builds it.
 *
 * @param current The step that is open.
 * @param isWrong Whether it went wrong.
 * @param onFirst Called as the first step is pressed from a later one, or null where there is no way back to it.
 */
@Composable
internal fun StepBar(
    current: CheckoutStep,
    modifier: Modifier = Modifier,
    isWrong: Boolean = false,
    onFirst: (() -> Unit)? = null
) {
    val strings = PantrixTheme.strings
    val described = checkoutWords.current.step(
        current.title,
        strings.number(current.ordinal + 1),
        strings.number(CheckoutStep.entries.size)
    )
    Row(
        modifier.fillMaxWidth().semantics { contentDescription = described },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CheckoutStep.entries.forEach { step ->
            Box(Modifier.weight(1f)) {
                Step(step, isCurrent = step == current, colour = colourOf(step, current, isWrong))
                // Over the step, which stays as it is drawn.
                if (step == CheckoutStep.Address && step < current && onFirst != null) ToFirst(onFirst)
            }
        }
    }
}

@Composable
private fun Step(step: CheckoutStep, isCurrent: Boolean, colour: Color) {
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(colour, RoundedCornerShape(3.dp)))
        PantrixText(
            step.title,
            style = type.footnote.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isCurrent) PantrixTheme.colors.textPrimary else PantrixTheme.colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ToFirst(onClick: () -> Unit) {
    PantrixButton(
        onClick = onClick,
        contentDescription = checkoutWords.current.toAddress,
        modifier = Modifier.laidOutAtHeight(StepHeight),
        variant = ButtonVariant.Text,
        fullWidth = true,
        style = ButtonStyle(
            shape = ShapeRole.ExtraSmall,
            medium = ButtonSizeStyle(height = StepHeight, horizontalPadding = 0.dp)
        ),
        tagKey = "to_address"
    ) {}
}

@Composable
private fun colourOf(step: CheckoutStep, current: CheckoutStep, isWrong: Boolean): Color = when {
    step == current && isWrong -> PantrixTheme.colors.danger.color
    step <= current -> PantrixTheme.colors.primary.color
    else -> PantrixTheme.colors.border
}

/** The bar of a step, the gap under it and its name. */
private val StepHeight = 30.dp
