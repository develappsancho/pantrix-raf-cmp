package com.pantrixapp.raf.feature.orders.pages.orders.views

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.BesidePane
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.chipColors
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Order
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.orders.ordersWords
import com.pantrixapp.raf.feature.orders.pages.order.views.components.rememberOrderTimes
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Action
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Effect
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Filter
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.State
import com.pantrixapp.raf.feature.orders.pages.orders.views.components.OrderCard
import com.pantrixapp.raf.feature.orders.pages.orders.views.components.WaitingOrder
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.elements.chip.PantrixChoiceChip
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param chosen The number of the order that was looked at last, or null where none was.
 * @param order An order's page, for its place beside the others.
 */
@Composable
internal fun OrdersScreen(
    state: State,
    onAction: (Action) -> Unit,
    chosen: String?,
    order: @Composable (id: String) -> Unit
) {
    val arrangement = OrdersArrangement.of(PantrixTheme.window)
    val beside = if (arrangement.showsOrder) state.besideOthers(chosen) else null
    val page = Page(state, onAction, pageEdges(), beside)
    val pane = @Composable { if (beside != null) key(beside) { order(beside) } }
    TestScope("orders") {
        when {
            // What is said of there being no order has the whole page.
            arrangement == OrdersArrangement.Alone || !state.hasOrders ->
                page.Orders(Sides(page.edges.margin, page.edges.end))

            arrangement == OrdersArrangement.Tabletop -> PantrixTabletopLayout(
                content = { pane() },
                controls = { page.Orders(Sides(page.edges.margin), reachesTop = false) },
                modifier = Modifier.fillMaxSize()
            )

            else -> BesidePane(
                page = { page.Orders(Sides(page.edges.marginBesidePane, reachesEnd = false)) },
                pane = pane
            )
        }
    }
}

/** Whether there is an order to stand beside the others, or one on its way. */
private val State.hasOrders: Boolean get() = shown?.isEmpty() != true && products !is LoadState.Failed

/** The order that is seen beside the others: the one chosen last, or the first where that one is not among them. */
private fun State.besideOthers(chosen: String?): String? {
    val shown = shown.takeIf { products is LoadState.Loaded } ?: return null
    return (shown.firstOrNull { it.id == chosen } ?: shown.firstOrNull())?.id
}

/**
 * What each part of the page is drawn from.
 *
 * @property beside The number of the order that stands beside the others, or null where none does.
 */
private class Page(val state: State, val onAction: (Action) -> Unit, val edges: PageEdges, val beside: String?)

/** What the page keeps from its sides, inside what scrolls. */
private class Sides(val start: Dp, val end: Dp = start, val reachesEnd: Boolean = true) {
    @Composable
    fun room(top: Dp = 0.dp, bottom: Dp = 0.dp, reachesTop: Boolean = false, reachesBottom: Boolean = false) =
        insideBars(
            start,
            top,
            bottom,
            reachesTop = reachesTop,
            reachesBottom = reachesBottom,
            reachesEnd = reachesEnd,
            end = end
        )
}

/** The title, what is shown, and the orders. */
@Composable
private fun Page.Orders(sides: Sides, reachesTop: Boolean = true) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier
                .padding(sides.room(edges.top, PantrixTheme.spacing.lg, reachesTop))
                .widthIn(max = Widest),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
        ) {
            Title()
            Filters()
        }
        Box(Modifier.fillMaxWidth().weight(1f)) { Content(sides) }
    }
}

@Composable
private fun Page.Title() {
    Row(Modifier.fillMaxWidth().heightIn(min = SquareSize), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(
            ordersWords.current.orders,
            Modifier.weight(1f),
            style = type.headline,
            role = TextRole.Heading(level = 1)
        )
        if (edges.hasStockroom || edges.isShort) StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })
    }
}

@Composable
private fun Page.Filters() {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Filter.entries.forEach { filter ->
            PantrixChoiceChip(
                filter.title(),
                selected = filter == state.filter,
                onSelect = { onAction(Action.SetFilter(filter)) },
                colors = chipColors(),
                tagKey = "filter_${filter.key}"
            )
        }
    }
}

@Composable
private fun Page.Content(sides: Sides) {
    val words = ordersWords.current
    val products = state.products.valueOrNull
    when {
        state.orders?.isEmpty() == true -> Message(
            sides,
            words.none,
            words.noneWords,
            RafIcons.Box,
            words.toShelf,
            tagKey = "shop"
        ) { onAction(Action.Open(Effect.Shop)) }

        state.products is LoadState.Failed -> Message(
            sides,
            words.failed,
            words.failedWords,
            RafIcons.Close,
            words.retry,
            tagKey = "retry"
        ) { onAction(Action.Retry) }

        state.shown == null || products == null -> Waiting(sides)

        state.shown.isEmpty() -> Message(
            sides,
            if (state.filter == Filter.Delivered) words.noneDelivered else words.noneOnTheWay,
            words.others,
            RafIcons.Box,
            words.seeAll,
            tagKey = "all"
        ) { onAction(Action.SetFilter(Filter.All)) }

        else -> Cards(state.shown, products, sides)
    }
}

@Composable
private fun Page.Cards(orders: List<Order>, products: Map<ProductId, Product>, sides: Sides) {
    val times = rememberOrderTimes(state.now)
    Scrolled(sides) {
        orders.forEach { order ->
            OrderCard(order, products, times, isChosen = order.id == beside) {
                onAction(Action.Open(Effect.One(order.id)))
            }
        }
    }
}

@Composable
private fun Waiting(sides: Sides) {
    val waiting = ordersWords.current.loading
    Scrolled(sides, Modifier.clearAndSetSemantics { contentDescription = waiting }) {
        repeat(LIKELY) { WaitingOrder() }
    }
}

@Composable
private fun Scrolled(sides: Sides, modifier: Modifier = Modifier, rows: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(sides.room(bottom = PantrixTheme.spacing.xl, reachesBottom = true)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = Widest).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            content = rows
        )
    }
}

/** Why there is no order to show, and what can be done. */
@Composable
private fun Message(
    sides: Sides,
    title: String,
    words: String,
    icon: ImageVector,
    button: String,
    tagKey: String,
    onClick: () -> Unit
) = FillingPage(
    least = 380.dp,
    spacing = 0.dp,
    contentPadding = sides.room(reachesBottom = true)
) { EmptyShelfMessage(title, words, icon, button, onClick, tagKey) }

@Composable
@ReadOnlyComposable
private fun Filter.title(): String = when (this) {
    Filter.All -> ordersWords.current.all
    Filter.OnTheWay -> ordersWords.current.onTheWay
    Filter.Delivered -> ordersWords.current.deliveredOnes
}

/** Rows wider than this are hard to read from one end to the other. */
private val Widest = 640.dp

/** How many orders a customer is likely to have, until they are read. */
private const val LIKELY = 3
