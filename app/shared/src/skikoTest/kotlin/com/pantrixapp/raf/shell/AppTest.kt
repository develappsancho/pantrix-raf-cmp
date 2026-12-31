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
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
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
        val shop = SampleShop(sampleCart, bank = bank)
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
        runOnIdle { router.select(Place.Orders) }
        waitUntilShown()
        onPantrixNode("Chip", "filter_all", "orders").assertIsSelected()
        runOnIdle { router.back() }
        waitUntilShown()
        onNodeWithText("This week's shelf").assertIsDisplayed()
    }

    @Test
    fun a_list_marks_the_search_in_the_bar_and_its_product_has_a_page_of_its_own() = app {
        press("Button", "all", scope = "discover")
        assertEquals(Route.Catalog(null), router.page)
        assertEquals(Place.Search, router.markedPlace)
        onNodeWithText("All shelves").assertIsDisplayed()
        press("Card", "product_71", scope = "catalog")
        assertEquals(Route.Product(71), router.page)
        press("IconButton", "back", scope = "product")
        press("IconButton", "back", scope = "catalog")
        assertEquals(Route.Root(Place.Discover), router.page)
    }

    @Test
    fun whoever_comes_to_search_has_the_field_finds_a_product_and_comes_back_to_what_was_found() = app {
        press("Card", "search", scope = "discover")
        assertEquals(Place.Search, router.place)
        val field = onPantrixNode("TextField", "query", "search")
        field.assertIsFocused()
        field.performTextInput("pan")
        waitForIdle()
        field.performImeAction()
        waitUntilShown()
        press("Card", "product_68", scope = "search")
        assertEquals(Route.Product(68), router.page)
        press("IconButton", "back", scope = "product")
        onNodeWithText("1 product found").assertIsDisplayed()
        // Coming back is no call to type.
        field.assertIsNotFocused()
        press("IconButton", "back", scope = "search")
        assertEquals(Place.Discover, router.place)
    }

    @Test
    fun as_the_window_gets_room_the_product_goes_beside_its_list_and_the_one_looked_at_last_comes_back(): TestResult {
        var window by mutableStateOf(BoardWindow.DuoClosed)
        val shop = SampleShop(Cart())
        return screenTest(BoardWindow.DuoOpen, content = { RafPreview(window) { SampleApp(router, shop) } }) {
            press("Button", "all", scope = "discover")
            press("Card", "product_71", scope = "catalog")
            window = BoardWindow.DuoOpen
            waitUntilShown()
            assertEquals(Route.Catalog(null), router.page)
            onPantrixNode("Card", "product_71", "catalog").assertIsSelected()
            press("Card", "product_54", scope = "catalog")
            assertEquals(Route.Catalog(null), router.page)
            press("Button", "add_to_cart", scope = "catalog.product")
            press("Button", "keep_shopping", scope = "catalog.product")
            onPantrixNode("Card", "product_54", "catalog").assertIsSelected()
            window = BoardWindow.DuoClosed
            waitUntilShown()
            assertEquals(Route.Product(54), router.page)
        }
    }

    @Test
    fun a_mouse_puts_a_product_in_the_cart_from_the_list() = app(BoardWindow.Desktop) {
        runOnIdle { router.open(Route.Catalog(null)) }
        waitUntilShown()
        onPantrixNode("Card", "product_71", "catalog").performMouseInput { moveTo(center) }
        waitForIdle()
        onPantrixNode("Button", "add_71", "catalog").performMouseInput { click() }
        waitForIdle()
        assertEquals(Route.Catalog(null), router.page)
        onNodeWithText("In your cart").assertIsDisplayed()
        onNodeWithText("1", useUnmergedTree = true).assertExists()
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
    fun the_order_that_was_placed_is_followed_among_the_others() = bought {
        press("Button", "checkout", scope = "cart")
        press("Button", "to_card", scope = "checkout")
        press("Button", "pay", scope = "checkout")
        press("Button", "follow", scope = "ordered")
        assertEquals(Route.Order("RF-2612-01"), router.page)
        onNodeWithText("Off the shelf").assertIsDisplayed()
        press("IconButton", "back", scope = "order")
        assertEquals(Route.Root(Place.Orders), router.page)
        assertEquals(1, router[Place.Cart].size)
        press("Card", "order_RF-1812-03", scope = "orders")
        assertEquals(Route.Order("RF-1812-03"), router.page)
        onNodeWithText("Delivered").assertIsDisplayed()
    }

    @Test
    fun as_the_window_gets_room_the_order_goes_beside_the_others_and_back(): TestResult {
        var window by mutableStateOf(BoardWindow.DuoClosed)
        val shop = SampleShop(Cart())
        router.select(Place.Orders)
        return screenTest(BoardWindow.DuoOpen, content = { RafPreview(window) { SampleApp(router, shop) } }) {
            press("Card", "order_RF-1812-03", scope = "orders")
            assertEquals(Route.Order("RF-1812-03"), router.page)
            window = BoardWindow.DuoOpen
            waitUntilShown()
            assertEquals(Route.Root(Place.Orders), router.page)
            onPantrixNode("Card", "order_RF-1812-03", "orders").assertIsSelected()
            press("Card", "order_RF-2612-01", scope = "orders")
            onNodeWithText("At your door on Wednesday").assertIsDisplayed()
            window = BoardWindow.DuoClosed
            waitUntilShown()
            assertEquals(Route.Order("RF-2612-01"), router.page)
        }
    }

    @Test
    fun a_phone_that_is_opened_while_a_page_comes_in_has_the_others_in_their_place(): TestResult {
        var window by mutableStateOf(BoardWindow.DuoClosed)
        val shop = SampleShop(Cart())
        router.select(Place.Orders)
        return screenTest(BoardWindow.DuoOpen, content = { RafPreview(window) { SampleApp(router, shop) } }) {
            val order = onPantrixNode("Card", "order_RF-1812-03", "orders")
            mainClock.autoAdvance = false
            order.performClick()
            mainClock.advanceTimeBy(200)
            window = BoardWindow.DuoOpen
            mainClock.autoAdvance = true
            waitUntilShown()
            // After the places at the side, 84 wide, and the page's margin.
            assertEquals(108.dp, order.getBoundsInRoot().left)
        }
    }

    @Test
    fun an_order_that_is_someone_elses_leads_to_the_orders(): TestResult {
        router.show(pagesAt("#order?id=RF-0101-07"))
        return app { assertEquals(Route.Root(Place.Orders), router.page) }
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

    @Test
    fun a_guest_signs_in_on_the_way_to_the_checkout_and_comes_back_to_the_cart(): TestResult {
        val shop = SampleShop(sampleCart, customer = null)
        router.select(Place.Cart)
        return screenTest(content = { SampleApp(router, shop) }) {
            press("Button", "checkout", scope = "cart")
            press("Button", "sign_in", scope = "cart")
            assertEquals(Route.SignIn, router.page)
            press("Card", "customer_2", scope = "sign_in")
            press("Button", "enter", scope = "sign_in")
            assertEquals(Route.Root(Place.Cart), router.page)
            press("Button", "checkout", scope = "cart")
            assertEquals(Route.Checkout, router.page)
        }
    }

    @Test
    fun whoever_signs_out_has_left_the_checkout_and_the_orders_too(): TestResult {
        val shop = SampleShop(sampleCart)
        router.show(Place.Cart, Route.Checkout)
        router.show(Place.Orders, Route.Order("RF-2612-01"))
        router.select(Place.Account)
        return screenTest(content = { SampleApp(router, shop) }) {
            onPantrixNode("ListItem", "sign_out", "account").performScrollTo()
            press("ListItem", "sign_out", scope = "account")
            press("Button", "sign_out_yes", scope = "account")
            onNodeWithText("You are looking round as a guest").assertIsDisplayed()
            assertEquals(listOf(1, 1), listOf(Place.Cart, Place.Orders).map { router[it].size })
        }
    }

    @Test
    fun a_guest_who_opens_the_checkouts_address_is_asked_first_who_the_order_is_for(): TestResult {
        val shop = SampleShop(sampleCart, customer = null)
        router.show(pagesAt("#checkout"))
        return screenTest(content = { SampleApp(router, shop) }) {
            assertEquals(Route.Root(Place.Cart), router.page)
        }
    }

    @Test
    fun the_saved_cards_have_a_page_of_their_own_and_the_way_back_leads_out_of_the_form_first(): TestResult {
        val shop = SampleShop(Cart())
        router.select(Place.Account)
        return screenTest(content = { WithWayBack { SampleApp(router, shop) } }) {
            press("ListItem", "cards", scope = "account")
            assertEquals(Route.Cards, router.page)
            press("Button", "add", scope = "cards")
            goBack()
            assertEquals(Route.Cards, router.page)
            onPantrixNode("Button", "add", "cards").assertIsDisplayed()
            goBack()
            assertEquals(Route.Root(Place.Account), router.page)
        }
    }

    @Test
    fun a_wide_window_says_who_is_in_the_shop_at_the_foot_of_its_places() = app(BoardWindow.Desktop) {
        onNodeWithText("Sample customer").assertIsDisplayed()
    }
}
