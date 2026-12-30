package com.pantrixapp.raf.feature.search.pages.search.views

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Action
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Effect
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.State
import com.pantrixui.testing.onPantrixNode
import kotlinx.coroutines.test.TestResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class SearchScreenTest {
    private val actions = mutableListOf<Action>()

    private fun screen(state: State, test: SkikoComposeUiTest.() -> Unit) =
        screenTest(content = { SearchScreen(state, actions::add) }, test = test)

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "search")

    private fun page(sample: SearchSample, window: BoardWindow = BoardWindow.Phone) =
        Drawn(sample.label, window) { SearchScreen(sample.state, actions::add) }

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to SearchArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to SearchArrangement.Wide,
            BoardWindow.DuoClosed to SearchArrangement.Narrow,
            BoardWindow.DuoOpen to SearchArrangement.Wide,
            BoardWindow.DuoUpright to SearchArrangement.Wide,
            BoardWindow.DuoAsABook to SearchArrangement.Book,
            BoardWindow.DuoOnATable to SearchArrangement.Tabletop,
            BoardWindow.FoldClosed to SearchArrangement.Narrow,
            BoardWindow.FoldOpen to SearchArrangement.Wide,
            BoardWindow.FoldUpright to SearchArrangement.Wide,
            BoardWindow.FoldAsABook to SearchArrangement.Book,
            BoardWindow.FoldOnATable to SearchArrangement.Tabletop,
            BoardWindow.TabletUpright to SearchArrangement.Wide,
            BoardWindow.TabletOnItsSide to SearchArrangement.Wide,
            BoardWindow.Desktop to SearchArrangement.Wide,
            BoardWindow.Web to SearchArrangement.Wide
        )
        assertEquals(expected, BoardWindow.entries.associateWith { SearchArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun an_earlier_search_and_the_shelves_are_one_press_away() = screen(SearchSample.Idle.state) {
        node("IconButton", "back").performClick()
        node("ListItem", "recent_1").performClick()
        node("Button", "clear_recents").performClick()
        node("Card", "category_kitchen").performClick()
        val told = listOf(
            Action.Open(Effect.Back),
            Action.SearchAgain("table lamp"),
            Action.ClearRecents,
            Action.Open(Effect.Catalog(ProductCategory.Kitchen))
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun what_is_typed_is_told_and_asked_for_by_the_keyboard() = screen(SearchSample.Idle.state) {
        node("TextField", "query").performTextInput("pan")
        waitForIdle()
        node("TextField", "query").performImeAction()
        assertEquals(listOf(Action.Type("pan"), Action.Search), actions.toList())
    }

    @Test
    fun someone_who_came_to_type_has_the_field_at_once_and_only_once(): TestResult {
        var isAsked by mutableStateOf(false)
        return screenTest(
            content = { SearchScreen(SearchSample.Idle.state, {}, isAsked) { isAsked = false } }
        ) {
            node("TextField", "query").assertIsNotFocused()
            isAsked = true
            waitForIdle()
            node("TextField", "query").assertIsFocused()
            assertFalse(isAsked)
        }
    }

    @Test
    fun while_one_types_a_product_is_one_press_away_and_so_is_everything_there_is() =
        screen(SearchSample.Typing.state) {
            onNodeWithText("Pan").assertIsDisplayed()
            node("ListItem", "product_68").performClick()
            node("Button", "all").performClick()
            assertEquals(listOf(Action.Open(Effect.Product(ProductId(68))), Action.Search), actions.toList())
        }

    @Test
    fun what_was_found_is_counted_and_opens() = screen(SearchSample.Found.state) {
        onNodeWithText("2 products found").assertIsDisplayed()
        onNodeWithContentDescription("Pan, $24.99, rated 2.8 out of 5").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.Product(ProductId(68)))), actions)
    }

    @Test
    fun where_there_is_no_answer_it_says_why_and_what_can_be_done() = eachScreen(
        listOf(SearchSample.None, SearchSample.Failed, SearchSample.Older, SearchSample.Slow).map { page(it) }
    ) { screen ->
        actions.clear()
        when (screen.name) {
            SearchSample.None.label -> {
                onNodeWithText("There is no bicycle on the shelf").assertIsDisplayed()
                node("Button", "shelves").performClick()
                assertEquals(listOf<Action>(Action.Open(Effect.Catalog(null))), actions)
            }

            SearchSample.Failed.label -> {
                node("Button", "retry").performClick()
                assertEquals(listOf<Action>(Action.Search), actions)
            }

            SearchSample.Older.label ->
                onNodeWithText("No connection. You see the shelf as it was last.").assertIsDisplayed()

            else -> {
                onNodeWithText("It is taking a while, we are still looking").assertIsDisplayed()
                onNodeWithContentDescription("The products are loading").assertExists()
            }
        }
    }

    @Test
    fun the_shelves_are_there_in_every_window() = eachScreen(
        BoardWindow.entries.map { page(SearchSample.Idle, it) }
    ) { node("Card", "category_home").performScrollTo().assertIsDisplayed() }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state_or_window() = assertNothingFound(
        SearchSample.entries.map { page(it) } + BoardWindow.entries.map { page(SearchSample.Idle, it) }
    )
}
