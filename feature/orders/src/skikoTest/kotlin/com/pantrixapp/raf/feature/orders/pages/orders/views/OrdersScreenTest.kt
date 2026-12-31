package com.pantrixapp.raf.feature.orders.pages.orders.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Action
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Effect
import com.pantrixapp.raf.feature.orders.pages.orders.OrdersContract.Filter
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OrdersScreenTest {
    private val actions = mutableListOf<Action>()

    private fun page(sample: OrdersSample, window: BoardWindow = BoardWindow.Phone, chosen: String? = null) =
        Drawn(sample.name, window) { DrawnOrders(sample, chosen, actions::add) }

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "orders")

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to OrdersArrangement.Alone,
            BoardWindow.PhoneOnItsSide to OrdersArrangement.Alone,
            BoardWindow.DuoClosed to OrdersArrangement.Alone,
            BoardWindow.DuoOpen to OrdersArrangement.BesideOrder,
            BoardWindow.DuoUpright to OrdersArrangement.Alone,
            BoardWindow.DuoAsABook to OrdersArrangement.BesideOrder,
            BoardWindow.DuoOnATable to OrdersArrangement.Tabletop,
            BoardWindow.FoldClosed to OrdersArrangement.Alone,
            BoardWindow.FoldOpen to OrdersArrangement.BesideOrder,
            BoardWindow.FoldUpright to OrdersArrangement.Alone,
            BoardWindow.FoldAsABook to OrdersArrangement.BesideOrder,
            BoardWindow.FoldOnATable to OrdersArrangement.Tabletop,
            BoardWindow.TabletUpright to OrdersArrangement.Alone,
            BoardWindow.TabletOnItsSide to OrdersArrangement.BesideOrder,
            BoardWindow.Desktop to OrdersArrangement.BesideOrder,
            BoardWindow.Web to OrdersArrangement.BesideOrder
        )
        assertEquals(expected, BoardWindow.entries.associateWith { OrdersArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() = screenTest(content = { DrawnOrders(OrdersSample.Filled, onAction = actions::add) }) {
        onNodeWithContentDescription("RF-2612-01, On the way, Today, 4 products, $74.96").performClick()
        onNodeWithContentDescription("RF-0712-02, Delivered, December 7, 4 products, $45.95").assertExists()
        node("Chip", "filter_all").assertIsSelected()
        node("Chip", "filter_on_the_way").performClick()
        node("IconButton", "stockroom").performClick()
        val told = listOf(
            Action.Open(Effect.One("RF-2612-01")),
            Action.SetFilter(Filter.OnTheWay),
            Action.Open(Effect.Stockroom)
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun the_order_that_is_looked_at_stands_beside_the_others() = eachScreen(
        listOf(BoardWindow.DuoOpen, BoardWindow.FoldAsABook, BoardWindow.DuoOnATable, BoardWindow.Desktop)
            .map { page(OrdersSample.Filled, it, chosen = "RF-1812-03") }
    ) {
        node("Card", "order_RF-1812-03").performScrollTo().assertIsSelected()
        node("Card", "order_RF-2612-01").assertIsNotSelected()
        onPantrixNode("Text", "number", scope = "orders.order").assertExists()
    }

    @Test
    fun the_first_stands_beside_them_where_none_of_those_shown_was_looked_at() = eachScreen(
        listOf(
            page(OrdersSample.Filled, BoardWindow.Desktop),
            page(OrdersSample.OnTheWay, BoardWindow.Desktop, chosen = "RF-1812-03")
        )
    ) {
        node("Card", "order_RF-2612-01").assertIsSelected()
        onNodeWithText("At your door on Wednesday").assertIsDisplayed()
    }

    @Test
    fun where_there_is_nothing_to_show_it_says_why_and_what_can_be_done() = eachScreen(
        listOf(OrdersSample.Empty, OrdersSample.Failed, OrdersSample.NoneOnTheWay, OrdersSample.NoneDelivered)
            .flatMap { listOf(page(it), page(it, BoardWindow.Desktop)) }
    ) { screen ->
        val (title, key, action) = when (OrdersSample.valueOf(screen.name)) {
            OrdersSample.Empty -> Triple("You have no orders yet", "shop", Action.Open(Effect.Shop))
            OrdersSample.Failed -> Triple("Your orders did not come", "retry", Action.Retry)
            OrdersSample.NoneOnTheWay -> Triple("Nothing is on its way", "all", Action.SetFilter(Filter.All))
            else -> Triple("Nothing was delivered yet", "all", Action.SetFilter(Filter.All))
        }
        actions.clear()
        onNodeWithText(title).assertIsDisplayed()
        node("Button", key).performClick()
        assertEquals(listOf(action), actions.toList())
    }

    @Test
    fun orders_on_their_way_are_said_to_be() = eachScreen(
        listOf(page(OrdersSample.Loading), page(OrdersSample.Loading, BoardWindow.Desktop))
    ) { onNodeWithContentDescription("Your orders are loading").assertExists() }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state_or_window() = assertNothingFound(
        OrdersSample.entries.map { page(it) } +
            listOf(BoardWindow.Desktop, BoardWindow.DuoOnATable, BoardWindow.DuoClosed)
                .map { page(OrdersSample.Filled, it) }
    )
}
