package com.pantrixapp.raf.feature.catalog.pages.catalog.views

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.domain.sampleCatalog
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Added
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Effect
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CatalogScreenTest {
    private val actions = mutableListOf<Action>()
    private val kitchen = CatalogSample.Kitchen.state

    private fun screen(
        state: State,
        window: BoardWindow = BoardWindow.Phone,
        chosen: ProductId? = null,
        test: SkikoComposeUiTest.() -> Unit
    ) = screenTest(
        window,
        content = { CatalogScreen(state, actions::add, chosen) { ProductPlace() } },
        test = test
    )

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "catalog")

    private fun list(sample: CatalogSample, window: BoardWindow = BoardWindow.Phone, chosen: ProductId? = null) =
        Drawn(sample.label, window) { CatalogScreen(sample.state, actions::add, chosen) { ProductPlace() } }

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to CatalogArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to CatalogArrangement.Short,
            BoardWindow.DuoClosed to CatalogArrangement.Narrow,
            BoardWindow.DuoOpen to CatalogArrangement.BesideProduct,
            BoardWindow.DuoUpright to CatalogArrangement.Upright,
            BoardWindow.DuoAsABook to CatalogArrangement.BesideProduct,
            BoardWindow.DuoOnATable to CatalogArrangement.Tabletop,
            BoardWindow.FoldClosed to CatalogArrangement.Narrow,
            BoardWindow.FoldOpen to CatalogArrangement.BesideProduct,
            BoardWindow.FoldUpright to CatalogArrangement.Upright,
            BoardWindow.FoldAsABook to CatalogArrangement.BesideProduct,
            BoardWindow.FoldOnATable to CatalogArrangement.Tabletop,
            BoardWindow.TabletUpright to CatalogArrangement.Upright,
            BoardWindow.TabletOnItsSide to CatalogArrangement.BesideProduct,
            BoardWindow.Desktop to CatalogArrangement.BesideFilter,
            BoardWindow.Web to CatalogArrangement.BesideFilter
        )
        assertEquals(expected, BoardWindow.entries.associateWith { CatalogArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() = screen(kitchen) {
        onNodeWithText("15 products").assertIsDisplayed()
        node("IconButton", "back").performClick()
        node("IconButton", "stockroom").performClick()
        node("Chip", "order").performClick()
        node("Chip", "order_cheapest").performClick()
        node("Button", "filter").performClick()
        onNodeWithContentDescription("Pot, $39.99, rated 3.2 out of 5").performClick()
        val told = listOf(
            Action.Open(Effect.Back),
            Action.Open(Effect.Stockroom),
            Action.OpenOrder,
            Action.SetOrder(ProductOrder.Cheapest),
            Action.OpenFilter,
            Action.Open(Effect.Product(ProductId(71)))
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun the_order_can_be_changed_and_the_list_filtered_in_every_window() = eachScreen(
        BoardWindow.entries.map { list(CatalogSample.Kitchen, it) }
    ) { screen ->
        actions.clear()
        val order = node("Chip", "order")
        // On a phone on its side it stands in the page's head, and scrolls nowhere.
        runCatching { order.performScrollTo() }
        order.performClick()
        assertEquals(listOf<Action>(Action.OpenOrder), actions)
        when (CatalogArrangement.of(screen.window.window(Density(1f)))) {
            CatalogArrangement.BesideFilter, CatalogArrangement.Tabletop ->
                onNodeWithTag("catalog.Slider_price").performScrollTo().assertIsDisplayed()

            CatalogArrangement.Short -> node("Chip", "filter").assertIsDisplayed()

            else -> node("Button", "filter").assertIsDisplayed()
        }
    }

    @Test
    fun a_mouse_finds_the_way_to_the_cart_on_a_product() = screen(kitchen, BoardWindow.Desktop) {
        onNodeWithText("Add to cart").assertDoesNotExist()
        node("Card", "product_54").performMouseInput { moveTo(center) }
        waitForIdle()
        node("Button", "add_54").performMouseInput { click() }
        val squeezer = sampleCatalog.first { it.id.number == 54 }
        assertEquals(listOf<Action>(Action.Add(squeezer)), actions, "and the product is not opened")
        node("Card", "product_71").performMouseInput { moveTo(center) }
        waitForIdle()
        node("Button", "add_54").assertDoesNotExist()
        node("Button", "add_71").assertExists()
    }

    @Test
    fun a_product_says_for_a_moment_what_became_of_the_press() = screen(
        CatalogSample.SoldOut.state.copy(added = Added(ProductId(71), quantity = 1)),
        BoardWindow.Desktop
    ) {
        node("Card", "product_71").performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithText("In your cart").assertIsDisplayed()
        // The squeezer is sold out: there is nothing to put in.
        node("Card", "product_54").performMouseInput { moveTo(center) }
        waitForIdle()
        node("Button", "add_54").assertDoesNotExist()
    }

    @Test
    fun the_price_is_set_with_the_keyboard_too() = screen(kitchen, BoardWindow.Desktop) {
        val slider = onNodeWithTag("catalog.Slider_price")
        slider.requestFocus()
        // The prices are 6 to 40, and none is asked for yet.
        slider.performKeyInput {
            pressKey(Key.DirectionLeft)
            pressKey(Key.MoveHome)
            pressKey(Key.DirectionRight)
        }
        val told = listOf(39, 6).map { Action.SetFilter(ProductFilter(most = Money.ofDollars(it))) }
        assertEquals<List<Action>>(told, actions.toList())
    }

    @Test
    fun each_part_of_a_filter_is_taken_away_by_itself_and_all_of_them_at_once() =
        screen(CatalogSample.Filtered.state) {
            onNodeWithText("8 products, filtered").assertIsDisplayed()
            node("ChipRemove", "rating").performClick()
            node("Chip", "clear_filter").performScrollTo().performClick()
            val withoutRating = ProductFilter(most = Money.ofDollars(20), isInStockOnly = true)
            assertEquals(listOf(Action.SetFilter(withoutRating), Action.SetFilter(ProductFilter())), actions.toList())
        }

    @Test
    fun an_order_is_chosen_in_its_sheet_and_then_taken() = screen(CatalogSample.Ordering.state) {
        node("ListItem", "order_popular").assertIsSelected()
        node("ListItem", "order_name").assertIsNotSelected().performClick()
        node("Button", "apply").performClick()
        assertEquals(listOf(Action.Draft(Sheet.Order(ProductOrder.Name)), Action.TakeDraft), actions.toList())
    }

    @Test
    fun a_filter_is_chosen_in_its_sheet_and_then_taken() = screen(CatalogSample.Filtering.state) {
        val draft = ProductFilter(most = Money.ofDollars(20), leastRating = 4, isInStockOnly = true)
        node("Chip", "rating_3").performClick()
        node("SwitchButton", "in_stock").performClick()
        val slider = onNodeWithTag("catalog.Slider_price")
        slider.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "$20 at most"))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(12f) }
        // All the way to the end is no limit.
        slider.performTouchInput { click(centerRight) }
        onNodeWithText("Show 8 products").performClick()
        node("Button", "clear").performClick()
        val told = listOf(
            Action.Draft(Sheet.Filter(draft.copy(leastRating = 3))),
            Action.Draft(Sheet.Filter(draft.copy(isInStockOnly = false))),
            Action.Draft(Sheet.Filter(draft.copy(most = Money.ofDollars(12)))),
            Action.Draft(Sheet.Filter(draft.copy(most = null))),
            Action.TakeDraft,
            Action.SetFilter(ProductFilter())
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun the_filter_beside_a_wide_list_holds_at_once() = screen(kitchen, BoardWindow.Desktop) {
        node("Chip", "rating_4").performClick()
        node("Card", "search").performClick()
        assertEquals(
            listOf(Action.SetFilter(ProductFilter(leastRating = 4)), Action.Open(Effect.Search)),
            actions.toList()
        )
    }

    @Test
    fun the_product_that_is_looked_at_stands_beside_the_list_or_the_first_where_none_was() = eachScreen(
        listOf(
            list(CatalogSample.Kitchen, BoardWindow.FoldOpen, chosen = ProductId(54)),
            list(CatalogSample.Kitchen, BoardWindow.DuoAsABook),
            // With no product to stand there the list has the whole page.
            list(CatalogSample.None, BoardWindow.FoldOpen),
            list(CatalogSample.Kitchen)
        )
    ) { screen ->
        val hasProduct = screen.window != BoardWindow.Phone && screen.name != CatalogSample.None.label
        val place = onNodeWithText("The product")
        if (hasProduct) place.assertIsDisplayed() else place.assertDoesNotExist()
        when (screen.window) {
            BoardWindow.DuoAsABook -> node("Card", "product_71").assertIsSelected()

            BoardWindow.FoldOpen if hasProduct -> {
                node("Card", "product_54").assertIsSelected()
                node("Card", "product_71").assertIsNotSelected()
            }

            else -> Unit
        }
    }

    @Test
    fun where_there_is_nothing_to_show_it_says_why_and_what_can_be_done() = eachScreen(
        listOf(
            CatalogSample.None,
            CatalogSample.Failed,
            CatalogSample.Loading,
            CatalogSample.End,
            CatalogSample.SoldOut
        )
            .map { list(it) }
    ) { screen ->
        actions.clear()
        when (screen.name) {
            CatalogSample.None.label -> {
                node("Button", "clear_filter").performClick()
                assertEquals(listOf<Action>(Action.SetFilter(ProductFilter())), actions)
            }

            CatalogSample.Failed.label -> {
                onNodeWithText("The kitchen shelf did not come").assertIsDisplayed()
                node("Button", "retry").performClick()
                assertEquals(listOf<Action>(Action.Refresh), actions)
            }

            CatalogSample.Loading.label -> onNodeWithContentDescription("The products are loading").assertExists()

            CatalogSample.End.label ->
                onNodeWithText("You have seen the only product for the home").assertIsDisplayed()

            else -> onNodeWithContentDescription("Citrus squeezer, \$8.99, Sold out").assertExists()
        }
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(CatalogSample.entries.map { list(it) })

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() =
        assertNothingFound(BoardWindow.entries.map { list(CatalogSample.Kitchen, it) })
}
