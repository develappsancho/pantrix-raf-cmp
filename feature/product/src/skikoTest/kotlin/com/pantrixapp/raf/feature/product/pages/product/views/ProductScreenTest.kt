package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.core.testing.waitUntilShown
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.sampleLamp
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsSample
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsScreen
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ProductScreenTest {
    private val actions = mutableListOf<Action>()
    private val loaded = ProductSample.Loaded.state

    private fun screen(
        state: State,
        window: BoardWindow = BoardWindow.Phone,
        test: SkikoComposeUiTest.() -> Unit
    ) = screenTest(window, content = { ProductScreen(state, actions::add) }, test = test)

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "product")

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to ProductArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to ProductArrangement.Beside,
            BoardWindow.DuoClosed to ProductArrangement.Card,
            BoardWindow.DuoOpen to ProductArrangement.Beside,
            BoardWindow.DuoUpright to ProductArrangement.Card,
            BoardWindow.DuoAsABook to ProductArrangement.Beside,
            BoardWindow.DuoOnATable to ProductArrangement.Tabletop,
            BoardWindow.FoldClosed to ProductArrangement.Card,
            BoardWindow.FoldOpen to ProductArrangement.Beside,
            BoardWindow.FoldUpright to ProductArrangement.Card,
            BoardWindow.FoldAsABook to ProductArrangement.Beside,
            BoardWindow.FoldOnATable to ProductArrangement.Tabletop,
            BoardWindow.TabletUpright to ProductArrangement.Card,
            BoardWindow.TabletOnItsSide to ProductArrangement.Beside,
            BoardWindow.Desktop to ProductArrangement.Wide,
            BoardWindow.Web to ProductArrangement.Wide
        )
        assertEquals(expected, BoardWindow.entries.associateWith { ProductArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() = screen(loaded.copy(quantity = 2)) {
        node("IconButton", "back").performClick()
        node("IconButton", "cart").performClick()
        onNodeWithTag("photo").performClick()
        node("IconButton", "fewer").performClick()
        node("IconButton", "more").performClick()
        node("Button", "add_to_cart").performClick()
        node("ListItem", "reviews").performClick()
        val told = listOf(
            Action.Open(Effect.Back),
            Action.Open(Effect.Cart),
            Action.OpenPhoto,
            Action.Fewer,
            Action.More,
            Action.AddToCart,
            Action.Open(Effect.Reviews(ProductId(47)))
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun a_narrow_page_has_the_way_to_the_cart_over_the_picture() = screen(loaded) {
        node("IconButton", "cart").assertIsDisplayed()
    }

    @Test
    fun a_page_beside_the_places_has_it_there_alone() = screen(loaded, BoardWindow.TabletUpright) {
        node("IconButton", "back").assertIsDisplayed()
        node("IconButton", "cart").assertDoesNotExist()
    }

    @Test
    fun a_wide_page_has_the_search_and_the_reviews_with_the_words() = screen(loaded, BoardWindow.Desktop) {
        node("Card", "search").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.Search)), actions)
        onNodeWithText("Benjamin Foster").assertExists()
        node("ListItem", "reviews").assertDoesNotExist()
    }

    @Test
    fun one_that_is_sold_out_can_be_asked_for() = screen(ProductSample.SoldOut.state) {
        node("Button", "tell_me").performClick()
        assertEquals(listOf<Action>(Action.AwaitStock), actions)
    }

    @Test
    fun one_that_was_asked_for_is_not_asked_for_again() = screen(ProductSample.Awaited.state) {
        node("Button", "tell_me").assertIsNotEnabled()
    }

    @Test
    fun a_product_that_is_gone_leads_to_the_shelf() = screen(ProductSample.Gone.state) {
        node("Button", "to_shelf").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.Catalog)), actions)
    }

    @Test
    fun one_that_failed_is_asked_for_again() = screen(ProductSample.Failed.state) {
        node("Button", "retry").performClick()
        assertEquals(listOf<Action>(Action.Retry), actions)
    }

    @Test
    fun what_loads_is_said() = screen(ProductSample.Loading.state) {
        onNodeWithContentDescription("The product is loading").assertExists()
    }

    @Test
    fun the_sheet_asks_where_to_go_from_here() = screen(loaded.copy(added = sampleAdded)) {
        onNodeWithText("Now in your cart").assertIsDisplayed()
        node("Button", "keep_shopping").performClick()
        node("Button", "go_to_cart").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.Shop), Action.Open(Effect.Cart)), actions)
    }

    @Test
    fun the_photo_comes_closer_by_its_buttons_and_closes() = screen(loaded.copy(showsPhoto = true)) {
        node("IconButton", "zoom_out").assertIsNotEnabled()
        repeat(3) {
            node("IconButton", "zoom_in").performClick()
            waitUntilShown()
        }
        onNodeWithText("4×").assertIsDisplayed()
        node("IconButton", "zoom_in").assertIsNotEnabled()
        node("IconButton", "close").performClick()
        assertEquals(listOf<Action>(Action.ClosePhoto), actions)
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(
        ProductSample.entries.map { sample -> Drawn(sample.label) { ProductScreen(sample.state, onAction = {}) } } +
            ReviewsSample.entries.map { sample ->
                Drawn("Reviews: ${sample.label}") { ReviewsScreen(sample.state, {}, {}) }
            } +
            Drawn("Photo") { PhotoOnItsGround(sampleLamp()) }
    )

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() = assertNothingFound(
        BoardWindow.entries.map { window -> Drawn("Loaded", window) { ProductScreen(loaded, onAction = {}) } }
    )
}
