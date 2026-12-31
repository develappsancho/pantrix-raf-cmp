package com.pantrixapp.raf.feature.orders.pages.orders.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.ProductThumb
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.countText
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.isDeliveredAt
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixapp.raf.feature.orders.pages.order.views.components.OrderTimes
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * An order among the others: its number, how far it is, what is in it and what it came to.
 *
 * @param isChosen Whether it is the one shown beside the others.
 */
@Composable
internal fun OrderCard(
    order: Order,
    products: Map<ProductId, Product>,
    times: OrderTimes,
    isChosen: Boolean,
    onClick: () -> Unit
) {
    val words = ordersWords.current
    val isDelivered = order.isDeliveredAt(times.now)
    val status = if (isDelivered) words.delivered else words.onTheWay
    val placed = words.pair(times.day(order.placedAt), order.bill.countText())
    val total = order.bill.total.text()
    val line = if (isChosen) PantrixTheme.colors.primary.color else PantrixTheme.colors.border
    PantrixCard(
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isChosen) 2.dp else 1.dp, line, PantrixTheme.shapes.xl)
            .semantics { selected = isChosen },
        variant = CardVariant.Filled,
        onClick = onClick,
        colors = CardColors(container = PantrixTheme.colors.surface),
        contentPadding = PaddingValues(PantrixTheme.spacing.lg),
        contentDescription = listOf(order.id, status, placed, total).joinToString(),
        tagKey = "order_${order.id}"
    ) {
        // The card says them already. iOS would say them after it once more: Pantrix UI finding 11.
        Column(
            Modifier.clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            Ends {
                PantrixText(order.id, style = type.code)
                Status(status, isDelivered)
            }
            Goods(order, products)
            Ends {
                PantrixText(placed, style = type.footnote, color = PantrixTheme.colors.textSecondary)
                PantrixText(total, style = type.price)
            }
        }
    }
}

/** Two things at the two ends of a line. */
@Composable
private fun Ends(both: @Composable () -> Unit) = Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
) { both() }

@Composable
private fun Status(words: String, isDelivered: Boolean) = Row(
    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
    verticalAlignment = Alignment.CenterVertically
) {
    val colour = if (isDelivered) PantrixTheme.colors.success.color else PantrixTheme.raf.few
    Box(Modifier.size(8.dp).background(colour, CircleShape))
    PantrixText(words, style = type.strongFootnote)
}

/** The first few products, and how many more there are. */
@Composable
private fun Goods(order: Order, products: Map<ProductId, Product>) {
    Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        order.lines.take(MOST).forEach { ProductThumb(products[it.id], ThumbSize) }
        val more = order.lines.size - MOST
        if (more > 0) {
            val neutral = PantrixTheme.colors.neutral
            Box(
                Modifier.size(ThumbSize).background(neutral.container, PantrixTheme.shapes.sm),
                contentAlignment = Alignment.Center
            ) {
                PantrixText(
                    "+${PantrixTheme.strings.number(more)}",
                    style = type.strongBody,
                    color = neutral.onContainer
                )
            }
        }
    }
}

/** An order's place while it is on its way to the page. */
@Composable
internal fun WaitingOrder() {
    ListCard {
        Column(
            Modifier.padding(PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            Ends {
                WaitingBar(Modifier.size(88.dp, 14.dp))
                WaitingBar(Modifier.size(72.dp, 14.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                repeat(MOST) { WaitingBar(Modifier.size(ThumbSize), PantrixTheme.shapes.sm) }
            }
            Ends {
                WaitingBar(Modifier.size(104.dp, 14.dp))
                WaitingBar(Modifier.size(64.dp, 16.dp))
            }
        }
    }
}

/** The most products that are shown. How many more there are is told. */
private const val MOST = 3
private val ThumbSize = 64.dp
