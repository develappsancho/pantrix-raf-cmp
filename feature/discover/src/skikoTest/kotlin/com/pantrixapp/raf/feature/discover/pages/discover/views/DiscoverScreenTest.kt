package com.pantrixapp.raf.feature.discover.pages.discover.views

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Action
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Effect
import com.pantrixui.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class DiscoverScreenTest {
    private val actions = mutableListOf<Action>()

    private fun screen(
        sample: DiscoverSample,
        window: BoardWindow = BoardWindow.Phone,
        test: SkikoComposeUiTest.() -> Unit
    ) = screenTest(window, content = { DiscoverScreen(sample.state, actions::add) }, test = test)

    private fun SkikoComposeUiTest.press(component: String, key: String) =
        onPantrixNode(component, key, scope = "discover").performClick()

    @Test
    fun each_press_is_told_by_where_it_leads() = screen(DiscoverSample.Guest) {
        press("Card", "product_47")
        press("Card", "search")
        press("Button", "all")
        press("Button", "sign_in")
        press("IconButton", "stockroom")
        val places = listOf(
            Effect.Product(ProductId(47)),
            Effect.Search,
            Effect.Catalog(null),
            Effect.SignIn,
            Effect.Stockroom
        )
        assertEquals(places.map(Action::Open), actions.toList())
    }

    @Test
    fun a_product_is_said_once() = screen(DiscoverSample.Filled) {
        val said = onPantrixNode("Card", "product_47", scope = "discover").fetchSemanticsNode().config
        assertEquals(listOf("Table lamp, \$49.99"), said[SemanticsProperties.ContentDescription])
        assertFalse(SemanticsProperties.Text in said)
    }

    @Test
    fun the_shelves_of_the_shop_are_pressed_on_a_table() = screen(DiscoverSample.Filled, BoardWindow.FoldOnATable) {
        press("Card", "category_kitchen")
        press("Card", "category_home")
        assertEquals(
            listOf(ProductCategory.Kitchen, ProductCategory.Home).map { Action.Open(Effect.Catalog(it)) },
            actions.toList()
        )
    }

    /** Seen on an iPhone Duo, whose clock stands at the screen's end: it narrowed the half at the start as well. */
    @Test
    fun a_strip_at_one_side_narrows_only_the_half_beside_it() = screenTest(
        window = BoardWindow.DuoAsABook,
        content = {
            CompositionLocalProvider(LocalPantrixScaffoldPadding provides PaddingValues(end = 80.dp)) {
                DiscoverScreen(DiscoverSample.Guest.state, actions::add)
            }
        },
        test = {
            fun right(component: String, key: String) =
                onPantrixNode(component, key, scope = "discover").fetchSemanticsNode().boundsInRoot.right
            val window = BoardWindow.DuoAsABook.size.width.value
            assertEquals(window / 2 - 32f, right("Button", "sign_in"), absoluteTolerance = 1f)
            assertEquals(window - 80f - 24f, right("Card", "search"), absoluteTolerance = 1f)
        }
    )

    @Test
    fun a_shelf_that_failed_is_asked_for_again() = screen(DiscoverSample.Failed) {
        press("Button", "retry")
        assertEquals(listOf<Action>(Action.Refresh), actions)
    }

    @Test
    fun a_pull_asks_for_the_shelf_again() = screen(DiscoverSample.Filled) {
        onRoot().performTouchInput { swipeDown(startY = height * 0.2f, endY = height * 0.8f) }
        waitForIdle()
        assertEquals(listOf<Action>(Action.Refresh), actions)
    }

    @Test
    fun a_mouse_does_not_pull() = screen(DiscoverSample.Filled, BoardWindow.Desktop) {
        onRoot().performMouseInput { repeat(10) { scroll(-3f) } }
        waitForIdle()
        assertEquals(emptyList(), actions)
    }

    @Test
    fun the_keyboard_goes_from_bay_to_bay_and_opens_one() = screen(DiscoverSample.Filled, BoardWindow.Desktop) {
        val lamp = onPantrixNode("Card", "product_47", scope = "discover")
        lamp.requestFocus()
        onRoot().performKeyInput { pressKey(Key.Tab) }
        lamp.assertIsNotFocused()
        onPantrixNode("Card", "product_46", scope = "discover").assertIsFocused()
        onRoot().performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf<Action>(Action.Open(Effect.Product(ProductId(46)))), actions)
    }

    @Test
    fun what_loads_is_said() = screen(DiscoverSample.Loading) {
        onNodeWithContentDescription("The shelf is loading").assertIsDisplayed()
    }

    @Test
    fun what_stands_in_a_bay_is_said() = screen(DiscoverSample.Filled) {
        onNodeWithContentDescription("Table lamp, \$49.99").assertIsDisplayed()
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state_or_window() = assertNothingFound(
        DiscoverSample.entries.map { sample -> Drawn(sample.label) { DiscoverScreen(sample.state) {} } } +
            BoardWindow.entries.map { window ->
                Drawn("Filled", window) { DiscoverScreen(DiscoverSample.Filled.state) {} }
            }
    )
}
