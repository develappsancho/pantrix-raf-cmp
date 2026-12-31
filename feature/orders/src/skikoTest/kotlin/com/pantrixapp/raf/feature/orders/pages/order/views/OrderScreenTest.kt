package com.pantrixapp.raf.feature.orders.pages.order.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.sampleTime
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.Action
import com.pantrixapp.raf.feature.orders.pages.order.OrderContract.State
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OrderScreenTest {
    private val actions = mutableListOf<Action>()
    private val onItsWay = OrderSample.OnItsWay.state

    private fun drawn(name: String, state: State, isBesideOrders: Boolean = false) =
        Drawn(name) { OrderScreen(state, actions::add, isBesideOrders) }

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "order")

    @Test
    fun the_title_says_the_day_it_is_at_the_door() = eachScreen(
        mapOf(
            sampleTime(26) to "At your door on Wednesday",
            sampleTime(29) to "At your door tomorrow",
            sampleTime(30, 9) to "At your door today",
            sampleTime(30, 15) to "Delivered"
        ).map { (now, title) -> drawn(title, onItsWay.copy(now = now)) }
    ) { screen -> onNodeWithText(screen.name).assertIsDisplayed() }

    @Test
    fun a_step_has_its_time_and_one_to_come_its_day_alone() =
        screenTest(content = { OrderScreen(onItsWay.copy(now = sampleTime(27)), {}) }) {
            onNodeWithText("Yesterday, 8:42 AM").assertIsDisplayed()
            onNodeWithText("In the morning of December 30").assertIsDisplayed()
            onNodeWithText("Wednesday, December 30").assertIsDisplayed()
            onNodeWithText("Off the shelf").assertIsSelected()
            onNodeWithText("Order received").assertIsNotSelected()
        }

    @Test
    fun the_hours_are_counted_and_the_digits_written_as_the_person_has_them() =
        screenTest(language = AppLanguage.Turkish, content = { DrawnOrder(OrderSample.OnItsWay) }) {
            onNodeWithText("Bugün, 08:42").assertIsDisplayed()
            onNodeWithText("30 Aralık sabahı").assertIsDisplayed()
            onNodeWithText("Çarşamba kapında").assertIsDisplayed()
        }

    @Test
    fun it_says_what_was_in_it_and_how_it_was_paid_for() = eachScreen(
        listOf(OrderSample.OnItsWay, OrderSample.ToPay, OrderSample.Delivered, OrderSample.Gone)
            .map { drawn(it.name, it.state) }
    ) { screen ->
        val said = when (OrderSample.valueOf(screen.name)) {
            OrderSample.OnItsWay -> listOf("2 pieces", "Paid, card •• 1200")
            OrderSample.ToPay -> listOf("Shipping", "$4.99", "To pay at the door")
            OrderSample.Delivered -> listOf("Paid at the door")
            else -> listOf("No longer on the shelf")
        }
        said.forEach { onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        if (screen.name == OrderSample.OnItsWay.name) onNodeWithText("Shipping").assertDoesNotExist()
    }

    @Test
    fun each_press_is_told_and_beside_the_others_there_is_no_way_back() = eachScreen(
        listOf(drawn("alone", OrderSample.Failed.state), drawn("beside", onItsWay, isBesideOrders = true))
    ) { screen ->
        if (screen.name == "alone") {
            node("Button", "retry").performClick()
            node("IconButton", "back").performClick()
            assertEquals(listOf(Action.Retry, Action.Back), actions.toList())
        } else {
            node("IconButton", "back").assertDoesNotExist()
        }
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() =
        assertNothingFound(OrderSample.entries.map { drawn(it.label, it.state) })
}
