package com.pantrixapp.raf.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.designsystem.preview.RafPreview
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.navigation.pagesAt
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.core.testing.waitUntilShown
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.Outcome
import com.pantrixapp.raf.domain.PaymentFailure
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixui.testing.onPantrixNode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestResult
import kotlin.test.Test
import kotlin.test.assertEquals

/** The whole app over a shop in memory: where each press leads, and the way back. */
@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val router = Router()

    private fun app(window: BoardWindow = BoardWindow.Phone, test: SkikoComposeUiTest.() -> Unit) =
        SampleShop(Cart()).let { shop -> screenTest(window, content = { SampleApp(router, shop) }, test = test) }

    /** The app at the cart, with what the boards have in it. */
    private fun bought(
        bank: suspend () -> Outcome<Unit, PaymentFailure> = { Outcome.Success(Unit) },
        test: SkikoComposeUiTest.() -> Unit
    ): TestResult {
        val shop = SampleShop(sampleCart, bank)
        router.select(Place.Cart)
        return screenTest(content = { WithWayBack { SampleApp(router, shop) } }, test = test)
    }

    private val wayBack = DirectNavigationEventInput()

    /** Stands in for the platform, whose way back a test has none of. */
    @Composable
    private fun WithWayBack(content: @Composable () -> Unit) {
        val owner = rememberNavigationEventDispatcherOwner(parent = null)
        DisposableEffect(owner) {
            owner.navigationEventDispatcher.addInput(wayBack)
            onDispose { owner.navigationEventDispatcher.removeInput(wayBack) }
        }
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner, content = content)
    }

    private fun SkikoComposeUiTest.goBack() {
        runOnIdle { wayBack.backCompleted() }
        waitUntilShown()
    }

    private fun SkikoComposeUiTest.press(component: String, key: String, scope: String? = null) {
        onPantrixNode(component, key, scope).performClick()
        waitUntilShown()
    }

    @Test
    fun a_product_is_opened_from_the_shelf_and_the_way_back_leads_to_it() = app {
        press("Card", "product_47", scope = "discover")
        assertEquals(Route.Product(47), router.page)
        press("ListItem", "reviews", scope = "product")
        onNodeWithText("Measures").assertExists()
        press("IconButton", "back", scope = "reviews")
        press("IconButton", "back", scope = "product")
        assertEquals(Route.Root(Place.Discover), router.page)
        onNodeWithText("This week's shelf").assertIsDisplayed()
    }

    @Test
    fun what_was_put_in_the_cart_is_counted_on_the_page_and_in_the_bar() = app {
        press("Card", "product_47", scope = "discover")
        press("IconButton", "more", scope = "product")
        press("Button", "add_to_cart", scope = "product")
        press("Button", "keep_shopping", scope = "product")
        assertEquals(Route.Root(Place.Discover), router.page)
        onNodeWithText("2", useUnmergedTree = true).assertExists()
    }

    @Test
    fun from_another_place_the_way_back_leads_to_where_the_shop_begins() = app {
        press("Card", "search", scope = "discover")
        assertEquals(Place.Search, router.place)
        onNodeWithText("This shelf is not up yet.").assertIsDisplayed()
        runOnIdle { router.back() }
        waitUntilShown()
        onNodeWithText("This week's shelf").assertIsDisplayed()
    }

    @Test
    fun a_list_marks_the_search_in_the_bar() = app {
        press("Button", "all", scope = "discover")
        assertEquals(Route.Catalog(null), router.page)
        assertEquals(Place.Search, router.markedPlace)
        onNodeWithText("All shelves").assertIsDisplayed()
    }

    @Test
    fun what_was_bought_is_paid_for_and_the_order_leads_back_to_the_shop() = bought {
        press("Button", "checkout", scope = "cart")
        press("Button", "to_card", scope = "checkout")
        press("Button", "pay", scope = "checkout")
        assertEquals(Route.Ordered("RF-2612-01"), router.page)
        onNodeWithText("Off the shelf, on its way").assertIsDisplayed()
        press("Button", "shop", scope = "ordered")
        assertEquals(Route.Root(Place.Discover), router.page)
        runOnIdle { router.select(Place.Cart) }
        waitUntilShown()
        onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun the_way_back_goes_by_the_checkouts_steps_and_asks_before_a_card_is_forgotten() = bought {
        press("Button", "checkout", scope = "cart")
        press("Button", "to_card", scope = "checkout")
        goBack()
        onNodeWithText("Where should it go?").assertIsDisplayed()
        press("Button", "to_card", scope = "checkout")
        onPantrixNode("FilledSecureTextField", "card_code", "checkout").performTextReplacement("12")
        waitUntilShown()
        goBack()
        assertEquals(Route.Checkout, router.page)
        onNodeWithText("Leave the checkout?").assertExists()
        press("Button", "leave", scope = "checkout")
        assertEquals(Route.Root(Place.Cart), router.page)
        goBack()
        assertEquals(Place.Discover, router.place)
    }

    @Test
    fun the_banks_answer_finds_the_person_at_another_place(): TestResult {
        val bank = CompletableDeferred<Outcome<Unit, PaymentFailure>>()
        return bought(bank = { bank.await() }) {
            press("Button", "checkout", scope = "cart")
            press("Button", "to_card", scope = "checkout")
            press("Button", "pay", scope = "checkout")
            runOnIdle { router.select(Place.Discover) }
            bank.complete(Outcome.Success(Unit))
            waitUntilShown()
            assertEquals(Place.Discover, router.place)
            assertEquals(Route.Ordered("RF-2612-01"), router[Place.Cart].last())
        }
    }

    @Test
    fun no_answer_from_the_bank_leads_to_the_orders() =
        bought(bank = { Outcome.Failed(PaymentFailure.Unanswered) }) {
            press("Button", "checkout", scope = "cart")
            press("Button", "to_card", scope = "checkout")
            press("Button", "pay", scope = "checkout")
            press("Button", "to_orders", scope = "checkout")
            assertEquals(Route.Root(Place.Orders), router.page)
            assertEquals(1, router[Place.Cart].size)
        }

    @Test
    fun as_the_window_gets_room_the_checkout_goes_beside_the_cart_with_what_was_written_and_back(): TestResult {
        var window by mutableStateOf(BoardWindow.FoldClosed)
        val shop = SampleShop(sampleCart)
        router.select(Place.Cart)
        return screenTest(BoardWindow.FoldOpen, content = { RafPreview(window) { SampleApp(router, shop) } }) {
            press("Button", "checkout", scope = "cart")
            press("Button", "to_card", scope = "checkout")
            onPantrixNode("FilledTextField", "card_number", "checkout").performTextReplacement("4242")
            waitUntilShown()
            window = BoardWindow.FoldOpen
            waitUntilShown()
            assertEquals(Route.Root(Place.Cart), router.page)
            onNodeWithText("Chopping board").assertIsDisplayed()
            onNodeWithText("4242").assertIsDisplayed()
            window = BoardWindow.FoldClosed
            waitUntilShown()
            assertEquals(Route.Checkout, router.page)
            onNodeWithText("4242").assertIsDisplayed()
        }
    }

    @Test
    fun an_order_this_device_does_not_have_leads_to_the_cart(): TestResult {
        router.show(pagesAt("#ordered?id=RF-0101-07"))
        return app { assertEquals(Route.Root(Place.Cart), router.page) }
    }

    @Test
    fun on_the_desktop_the_places_are_written_at_the_side() = app(BoardWindow.Desktop) {
        onNodeWithText("Discover").assertIsSelected()
        onNodeWithText("Cart").performClick()
        waitUntilShown()
        assertEquals(Place.Cart, router.place)
        onNodeWithText("Stockroom").performClick()
        waitUntilShown()
        assertEquals(Route.Stockroom, router.page)
    }
}
