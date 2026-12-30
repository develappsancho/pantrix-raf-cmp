package com.pantrixapp.raf.feature.checkout.pages.ordered.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.NamedRow
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.SquareButton
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.dayText
import com.pantrixapp.raf.core.designsystem.parts.digits
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.shelf.BoughtShelf
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.QuietButton
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.TwoButtons
import com.pantrixapp.raf.feature.checkout.pages.ordered.OrderedContract.State
import com.pantrixapp.raf.feature.checkout.pages.views.CheckoutStep
import com.pantrixapp.raf.feature.checkout.pages.views.StepBar
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun OrderedScreen(state: State, onFollow: () -> Unit, onShop: () -> Unit) {
    val isShort = PantrixTheme.window.isShort
    val edges = pageEdges()
    val top = if (isShort || PantrixTheme.window.run { isNarrow && !hasColumn }) 0.dp else edges.top
    TestScope("ordered") {
        Column(
            Modifier.fillMaxSize().padding(
                insideBars(edges.margin, top, bottom = narrowFoot(PantrixTheme.spacing.md), end = edges.end)
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val part = Modifier.widthIn(max = if (isShort) 760.dp else 480.dp)
            PageHead(checkoutWords.current.ordered, onBack = null, part) {
                SquareButton(RafIcons.Close, checkoutWords.current.close, onShop, tagKey = "close")
            }
            StepBar(CheckoutStep.Done, part.padding(top = PantrixTheme.spacing.md))
            val scrolled = part
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = if (isShort) PantrixTheme.spacing.md else PantrixTheme.spacing.xl)
            val gap = Arrangement.spacedBy(PantrixTheme.spacing.xl)
            if (isShort) {
                Row(scrolled, horizontalArrangement = gap) {
                    Bought(state.products, Modifier.weight(1f))
                    Column(Modifier.weight(1f), verticalArrangement = gap) { Said(state.order) }
                }
            } else {
                Column(scrolled, verticalArrangement = gap) {
                    Bought(state.products)
                    Said(state.order)
                }
            }
            TwoButtons(isInOneRow = isShort, part.padding(top = PantrixTheme.spacing.md)) { room ->
                MainButton(checkoutWords.current.follow, onFollow, tagKey = "follow", room)
                QuietButton(checkoutWords.current.toShop, tagKey = "shop", room, onClick = onShop)
            }
        }
    }
}

@Composable
private fun Said(order: Order?) {
    if (order == null) return
    Arrival(order)
    Facts(order)
}

/** What was bought, or its place while it is on its way. Where it is not to be had the page does without. */
@Composable
private fun Bought(products: LoadState<List<Product>, ShopFailure>, modifier: Modifier = Modifier) {
    val room = modifier.fillMaxWidth().height(212.dp)
    when (products) {
        LoadState.Loading -> WaitingBar(room, RoundedCornerShape(24.dp))
        is LoadState.Loaded -> if (products.value.isNotEmpty()) BoughtShelf(products.value, room)
        is LoadState.Failed -> Unit
    }
}

@Composable
private fun Arrival(order: Order) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = PantrixTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PantrixText(
            checkoutWords.current.onItsWay,
            style = type.headline,
            textAlign = TextAlign.Center,
            role = TextRole.Heading(level = 2)
        )
        PantrixText(
            checkoutWords.current.arrives(order.arrivesOn.dayText()),
            style = type.body,
            color = PantrixTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Facts(order: Order) {
    val total = order.bill.total.text()
    ListCard {
        NamedRow(checkoutWords.current.order, order.id, isCode = true)
        PantrixHorizontalDivider()
        when (val payment = order.payment) {
            is Order.Payment.Card -> {
                NamedRow(checkoutWords.current.paid, total)
                PantrixHorizontalDivider()
                val digits = PantrixTheme.strings.digits(payment.lastFour)
                NamedRow(checkoutWords.current.card, "•• $digits")
            }

            Order.Payment.OnDelivery -> NamedRow(checkoutWords.current.toPay, total)
        }
    }
}
