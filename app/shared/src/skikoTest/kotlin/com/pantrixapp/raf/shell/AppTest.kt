package com.pantrixapp.raf.shell

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.core.testing.waitUntilShown
import com.pantrixapp.raf.domain.Cart
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

/** The whole app over a shop in memory: where each press leads, and the way back. */
@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val router = Router()

    private fun app(window: BoardWindow = BoardWindow.Phone, test: SkikoComposeUiTest.() -> Unit) =
        SampleShop(Cart()).let { shop -> screenTest(window, content = { SampleApp(router, shop) }, test = test) }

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
