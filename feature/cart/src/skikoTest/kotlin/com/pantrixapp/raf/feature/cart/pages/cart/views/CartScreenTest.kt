package com.pantrixapp.raf.feature.cart.pages.cart.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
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
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.State
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CartScreenTest {
    private val actions = mutableListOf<Action>()
    private val filled = CartSample.Filled.state

    private fun screen(state: State, test: SkikoComposeUiTest.() -> Unit) =
        screenTest(content = { CartScreen(state, actions::add) { CheckoutPlace() } }, test = test)

    private fun SkikoComposeUiTest.node(component: String, key: String, scope: String = "cart") =
        onPantrixNode(component, key, scope = scope)

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to CartArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to CartArrangement.BesideBill,
            BoardWindow.DuoClosed to CartArrangement.Narrow,
            BoardWindow.DuoOpen to CartArrangement.BesideCheckout,
            BoardWindow.DuoUpright to CartArrangement.Narrow,
            BoardWindow.DuoAsABook to CartArrangement.BesideCheckout,
            BoardWindow.DuoOnATable to CartArrangement.Tabletop,
            BoardWindow.FoldClosed to CartArrangement.Narrow,
            BoardWindow.FoldOpen to CartArrangement.BesideCheckout,
            BoardWindow.FoldUpright to CartArrangement.Narrow,
            BoardWindow.FoldAsABook to CartArrangement.BesideCheckout,
            BoardWindow.FoldOnATable to CartArrangement.Tabletop,
            BoardWindow.TabletUpright to CartArrangement.Narrow,
            BoardWindow.TabletOnItsSide to CartArrangement.BesideCheckout,
            BoardWindow.Desktop to CartArrangement.BesideBill,
            BoardWindow.Web to CartArrangement.BesideBill
        )
        assertEquals(expected, BoardWindow.entries.associateWith { CartArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() = screen(filled) {
        node("IconButton", "stockroom").performClick()
        node("IconButton", "fewer", "cart.line_49").performClick()
        node("IconButton", "more", "cart.line_49").performClick()
        node("IconButton", "fewer", "cart.line_47").assertIsNotEnabled()
        onNodeWithContentDescription("Take Chopping board out").performClick()
        node("ListItem", "address").performClick()
        node("Button", "checkout").performClick()
        val told = listOf(
            Action.Open(Effect.Stockroom),
            Action.SetQuantity(ProductId(49), 1),
            Action.SetQuantity(ProductId(49), 3),
            Action.Remove(ProductId(53)),
            Action.Checkout,
            Action.Checkout
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun the_way_to_pay_is_there_in_every_window_or_the_checkout_itself_is() = eachScreen(
        BoardWindow.entries.map { window -> Drawn("Cart", window) { CartScreen(filled, {}) { CheckoutPlace() } } }
    ) { screen ->
        if (CartArrangement.of(screen.window.window(Density(1f))).showsCheckout) {
            onNodeWithText("The checkout").assertIsDisplayed()
            node("Button", "checkout").assertDoesNotExist()
        } else {
            // In a bar that stays, or in a card that scrolls where the window is low.
            val button = node("Button", "checkout")
            runCatching { button.performScrollTo() }
            button.assertIsDisplayed()
            onAllNodesWithText("\$74.96").onLast().assertExists()
        }
    }

    @Test
    fun what_was_taken_out_is_said_and_can_be_put_back() = screen(CartSample.TakenOut.state) {
        onNodeWithText("Black mug is out of the cart").assertIsDisplayed()
        node("SnackbarAction", "removed").performClick()
        waitForIdle()
        assertEquals(listOf<Action>(Action.PutBack), actions)
    }

    @Test
    fun a_guest_is_asked_who_the_order_is_for_over_the_cart_or_beside_it() = eachScreen(
        listOf(BoardWindow.Phone, BoardWindow.FoldOpen).map { window ->
            Drawn("Asked", window) {
                CartScreen(CartSample.AskedForCustomer.state, actions::add) { CheckoutPlace() }
            }
        }
    ) { screen ->
        actions.clear()
        if (screen.window == BoardWindow.Phone) {
            node("Button", "stay").performClick()
        } else {
            node("Button", "stay").assertDoesNotExist()
            onNodeWithText("The checkout").assertDoesNotExist()
        }
        node("Button", "sign_in").performClick()
        assertEquals(Action.Open(Effect.SignIn), actions.last())
    }

    @Test
    fun an_empty_cart_leads_to_the_shelf() = screen(CartSample.Empty.state) {
        node("Button", "shop").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.Shop)), actions)
    }

    @Test
    fun a_cart_that_could_not_be_read_is_tried_again() = screen(CartSample.Failed.state) {
        node("Button", "retry").performClick()
        assertEquals(listOf<Action>(Action.Retry), actions)
    }

    @Test
    fun while_the_products_are_on_their_way_nothing_is_paid_for() = screen(CartSample.Loading.state) {
        onNodeWithContentDescription("Your cart is loading").assertExists()
        node("Button", "checkout").assertIsNotEnabled()
    }

    @Test
    fun a_cart_that_went_empty_by_itself_says_why() = screen(CartSample.AllSoldOut.state) {
        onNodeWithText("Black mug: sold out", substring = true).assertIsDisplayed()
        onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(
        CartSample.entries.map { sample -> Drawn(sample.label) { CartScreen(sample.state, {}) {} } }
    )

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() = assertNothingFound(
        BoardWindow.entries.map { window -> Drawn("Filled", window) { CartScreen(filled, {}) {} } }
    )
}
