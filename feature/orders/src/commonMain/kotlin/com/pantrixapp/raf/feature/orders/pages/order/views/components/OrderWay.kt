package com.pantrixapp.raf.feature.orders.pages.order.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.OrderStep
import com.pantrixapp.raf.domain.stepAt
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/** How far an order has come, one step under the other. Pantrix UI has no such part, so Raf builds it. */
@Composable
internal fun OrderWay(order: Order, times: OrderTimes) {
    val current = order.stepAt(times.now)
    ListCard {
        Column(Modifier.padding(horizontal = PantrixTheme.spacing.lg, vertical = 18.dp)) {
            OrderStep.entries.forEach { step ->
                Row(
                    Modifier.height(IntrinsicSize.Min).semantics(mergeDescendants = true) {
                        selected = step == current
                    },
                    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
                ) {
                    Sign(step, current)
                    StepWords(step.title(), times.time(step, order), isReached = step <= current, step.isLast)
                }
            }
        }
    }
}

private val OrderStep.isLast: Boolean get() = this == OrderStep.entries.last()

@Composable
private fun StepWords(title: String, time: String, isReached: Boolean, isLast: Boolean) {
    val quiet = PantrixTheme.colors.textSecondary
    Column(Modifier.padding(top = 2.dp, bottom = if (isLast) 0.dp else PantrixTheme.spacing.lg)) {
        PantrixText(title, style = type.strongBody, color = if (isReached) PantrixTheme.colors.textPrimary else quiet)
        PantrixText(time, style = type.footnote, color = quiet)
    }
}

/** The mark of a step, and the line on to the next one, whose mark covers the line's end. */
@Composable
private fun Sign(step: OrderStep, current: OrderStep) {
    // The last step is done as soon as it is come to.
    val isDone = step < current || current.isLast
    val green = PantrixTheme.colors.primary
    val pale = PantrixTheme.colors.border
    Box(
        Modifier.width(MarkSize).fillMaxHeight().drawBehind {
            if (step.isLast) return@drawBehind
            val wide = LineWidth.toPx()
            drawRect(
                if (isDone) green.color else pale,
                topLeft = Offset((size.width - wide) / 2, MarkSize.toPx() / 2),
                size = Size(wide, size.height)
            )
        }
    ) {
        val ground = if (isDone) green.color else PantrixTheme.colors.surface
        Box(
            Modifier.size(MarkSize).background(ground, CircleShape).then(
                when {
                    isDone -> Modifier
                    step == current -> Modifier.border(7.dp, green.color, CircleShape)
                    else -> Modifier.border(3.dp, pale, CircleShape)
                }
            ),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) PantrixIcon(RafIcons.Check, contentDescription = null, size = 14.dp, tint = green.onColor)
        }
    }
}

@Composable
@ReadOnlyComposable
private fun OrderStep.title(): String = when (this) {
    OrderStep.Received -> ordersWords.current.stepReceived
    OrderStep.OffTheShelf -> ordersWords.current.stepOffTheShelf
    OrderStep.OnTheRound -> ordersWords.current.stepOnTheRound
    OrderStep.Delivered -> ordersWords.current.stepDelivered
}

private val MarkSize = 24.dp
private val LineWidth = 4.dp
