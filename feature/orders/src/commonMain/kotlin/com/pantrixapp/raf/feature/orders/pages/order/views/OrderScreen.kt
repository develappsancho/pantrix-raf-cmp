package com.pantrixapp.raf.feature.orders.pages.order.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Action
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.State
import com.pantrixapp.raf.feature.orders.pages.order.views.components.OrderWay
import com.pantrixapp.raf.feature.orders.pages.order.views.components.OrderedGoods
import com.pantrixapp.raf.feature.orders.pages.order.views.components.rememberOrderTimes
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param isBesideOrders Whether the page stands beside the other orders.
 */
@Composable
internal fun OrderScreen(state: State, onAction: (Action) -> Unit, isBesideOrders: Boolean = false) {
    TestScope("order") { if (isBesideOrders) BesideOrders(state, onAction) else Alone(state, onAction) }
}

@Composable
private fun Alone(state: State, onAction: (Action) -> Unit) {
    val edges = pageEdges()
    Column(Modifier.fillMaxSize()) {
        PageHead(
            ordersWords.current.order,
            onBack = { onAction(Action.Back) },
            Modifier.padding(insideBars(edges.margin, edges.top, reachesBottom = false, end = edges.end))
        )
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    insideBars(
                        edges.margin,
                        PantrixTheme.spacing.xl,
                        PantrixTheme.spacing.xl,
                        reachesTop = false,
                        end = edges.end
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { Parts(state, onAction) }
    }
}

/** Beside the orders the page has their margins, and not those of the narrow half it is in. */
@Composable
private fun BesideOrders(state: State, onAction: (Action) -> Unit) {
    val margin = maxOf(PantrixTheme.layout.margin, PantrixTheme.spacing.xxl)
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Its title is on the line of the one beside it, which stands in the middle of a higher row.
            .padding(insideBars(margin, margin + PantrixTheme.spacing.xs, margin, reachesStart = false))
    ) { Parts(state, onAction) }
}

@Composable
private fun Parts(state: State, onAction: (Action) -> Unit) {
    val order = state.order ?: return
    val times = rememberOrderTimes(state.now)
    Column(Modifier.widthIn(max = Widest), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        Head(order, times.title(order))
        OrderWay(order, times)
        OrderedGoods(order, state.products, state.now) { onAction(Action.Retry) }
    }
}

@Composable
private fun Head(order: Order, title: String) {
    Column(Modifier.fillMaxWidth()) {
        PantrixText(title, style = type.headline, role = TextRole.Heading(level = 2))
        PantrixText(order.id, style = type.code, color = PantrixTheme.colors.textSecondary, tagKey = "number")
    }
}

/** Rows wider than this are hard to read from one end to the other. */
private val Widest = 640.dp
