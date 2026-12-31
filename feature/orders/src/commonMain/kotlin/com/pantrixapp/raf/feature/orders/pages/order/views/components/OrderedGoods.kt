package com.pantrixapp.raf.feature.orders.pages.order.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.NamedRow
import com.pantrixapp.raf.core.designsystem.parts.ProductThumb
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.digits
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.shippingText
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.domain.isDeliveredAt
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import kotlin.time.Instant

/** What was bought, one under the other, and what it came to. */
@Composable
internal fun OrderedGoods(
    order: Order,
    products: LoadState<Map<ProductId, Product>, ShopFailure>,
    now: Instant,
    onRetry: () -> Unit
) {
    ListCard {
        when (products) {
            is LoadState.Failed -> NotRead(onRetry)
            is LoadState.Loaded -> order.lines.forEach { BoughtRow(it, products.value[it.id]) }
            LoadState.Loading -> order.lines.forEach { WaitingRow(it) }
        }
        if (order.bill.shipping != Money.Zero) {
            NamedRow(ordersWords.current.shipping, order.bill.shippingText())
            PantrixHorizontalDivider()
        }
        GoodsRow(least = 56.dp) {
            PantrixText(
                paidText(order, now),
                Modifier.weight(1f),
                style = type.body,
                color = PantrixTheme.colors.textSecondary
            )
            PantrixText(order.bill.total.text(), style = type.subtitle, tagKey = "total")
        }
    }
}

/** A row of the card, read out as one. */
@Composable
private fun GoodsRow(least: Dp, content: @Composable RowScope.() -> Unit) = Row(
    Modifier
        .fillMaxWidth()
        .heightIn(min = least)
        .padding(horizontal = PantrixTheme.spacing.lg)
        .semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
    verticalAlignment = Alignment.CenterVertically,
    content = content
)

/** @param product Null for one that has left the shelf since. */
@Composable
private fun BoughtRow(line: Cart.Line, product: Product?) = LineRow(line, { ProductThumb(product, ThumbSize) }) {
    PantrixText(product?.name ?: ordersWords.current.gone, style = type.strongBody, maxLines = 1)
}

@Composable
private fun WaitingRow(line: Cart.Line) =
    LineRow(line, { WaitingBar(Modifier.size(ThumbSize), PantrixTheme.shapes.sm) }) {
        WaitingBar(Modifier.padding(vertical = 3.dp).size(110.dp, 14.dp))
    }

@Composable
private fun LineRow(line: Cart.Line, picture: @Composable () -> Unit, name: @Composable () -> Unit) {
    GoodsRow(least = 68.dp) {
        picture()
        Column(Modifier.weight(1f)) {
            name()
            PantrixText(
                ordersWords.current.pieces(line.quantity, PantrixTheme.strings.number(line.quantity)),
                style = type.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
        PantrixText(line.total.text(), style = type.price, maxLines = 1)
    }
    PantrixHorizontalDivider()
}

@Composable
private fun NotRead(onRetry: () -> Unit) {
    Column(
        Modifier.padding(PantrixTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixText(ordersWords.current.goodsFailed, style = type.body)
        PantrixButton(
            ordersWords.current.retry,
            onRetry,
            variant = ButtonVariant.Outline,
            fullWidth = true,
            colors = quietButtonColors(),
            tagKey = "retry"
        )
    }
    PantrixHorizontalDivider()
}

/** How it was paid for, or is to be. */
@Composable
@ReadOnlyComposable
private fun paidText(order: Order, now: Instant): String = when (val payment = order.payment) {
    is Order.Payment.Card -> ordersWords.current.paidCard(PantrixTheme.strings.digits(payment.lastFour))

    Order.Payment.OnDelivery ->
        if (order.isDeliveredAt(now)) ordersWords.current.paidAtDoor else ordersWords.current.toPay
}

private val ThumbSize = 48.dp
