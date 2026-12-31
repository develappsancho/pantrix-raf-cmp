package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.Scenario
import com.pantrixapp.raf.domain.ServerDraft
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.AppClosing
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class StockroomScreenTest {
    private val actions = mutableListOf<Action>()

    private fun drawn(
        sample: StockroomSample,
        window: BoardWindow = BoardWindow.Phone,
        closing: AppClosing = AppClosing.Closes
    ) = Drawn(sample.name, window) { DrawnStockroom(sample, closing, actions::add) }

    private fun screen(sample: StockroomSample, test: SkikoComposeUiTest.() -> Unit) =
        screenTest(content = { DrawnStockroom(sample, onAction = actions::add) }, test = test)

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "stockroom")

    @Test
    fun each_press_is_told_in_a_window_of_each_kind() = eachScreen(
        listOf(BoardWindow.Phone, BoardWindow.DuoClosed, BoardWindow.DuoOnATable, BoardWindow.Desktop)
            .map { drawn(StockroomSample.Set, it) }
    ) {
        val set = StockroomSample.Set.state.scenarios
        actions.clear()
        node("ListItem", "server").performScrollTo().performClick()
        Scenario.entries.forEach { scenario ->
            node("ListItem", "scenario_${scenario.key}").performScrollTo().performClick()
            val switch = node("SwitchButton", "set_${scenario.key}")
            if (scenario in set) switch.assertIsOn() else switch.assertIsOff()
            switch.performClick()
        }
        node("Button", "clear").performClick()
        val told = Scenario.entries.flatMap { listOf(Action.Open(Page.One(it)), Action.Set(it, isOn = it !in set)) }
        assertEquals(listOf(Action.Open(Page.Server)) + told + Action.AskToClear, actions.toList())
    }

    @Test
    fun it_is_closed_by_its_cross_as_a_page_and_at_the_side() = eachScreen(
        listOf(drawn(StockroomSample.Set), drawn(StockroomSample.Set, BoardWindow.Desktop))
    ) { screen ->
        actions.clear()
        if (screen.window == BoardWindow.Phone) {
            node("IconButton", "close").performClick()
        } else {
            onPantrixNode("SheetClose", "stockroom").performClick()
        }
        assertEquals(listOf<Action>(Action.Close), actions.toList())
    }

    @Test
    fun the_name_to_look_for_is_there_for_whoever_is_signed_in() =
        screen(StockroomSample.Set) { node("Text", "customer").assertTextContains("raf-emilys") }

    @Test
    fun nothing_is_taken_down_where_nothing_is_set() = screen(StockroomSample.Guest) {
        onNodeWithText("a guest").assertIsDisplayed()
        onNodeWithText("Measuring is off").assertIsDisplayed()
        node("Button", "clear").assertIsNotEnabled()
    }

    @Test
    fun the_question_says_how_many_go() = screen(StockroomSample.Clearing) {
        onNodeWithText("2 scenarios go", substring = true).assertIsDisplayed()
        node("Button", "clear_no").performClick()
        node("Button", "clear_yes").performClick()
        assertEquals(listOf(Action.Keep, Action.Clear), actions.toList())
    }

    @Test
    fun a_scenario_is_played_from_its_page_and_the_page_is_gone_back_from() = eachScreen(
        StockroomSample.entries.filter { it.state.page is Page.One }
            .flatMap { listOf(drawn(it), drawn(it, BoardWindow.Desktop)) }
    ) { screen ->
        val scenario = (StockroomSample.valueOf(screen.name).state.page as Page.One).scenario
        actions.clear()
        node("Button", "play").performClick()
        node("IconButton", "back").performClick()
        assertEquals(listOf(Action.Play(scenario), Action.Back), actions.toList())
    }

    @Test
    fun a_server_is_written_and_told_what_is_wrong() = eachScreen(
        listOf(drawn(StockroomSample.Server), drawn(StockroomSample.ServerFaults))
    ) { screen ->
        actions.clear()
        if (screen.name == StockroomSample.Server.name) {
            node("Button", "save").assertIsNotEnabled()
            node("FilledTextField", "address").performTextInput("https://a.example")
            node("ListItem", "demo").performScrollTo().performClick()
            val written = Action.SetDraft(ServerDraft("https://a.example"))
            assertEquals(listOf(written, Action.ToDemoServer), actions.toList())
        } else {
            onNodeWithText("The address has to begin with https").performScrollTo().assertIsDisplayed()
            onNodeWithText("This is a CI key", substring = true).performScrollTo().assertIsDisplayed()
            node("Button", "save").performClick()
            assertEquals(listOf<Action>(Action.Save), actions.toList())
        }
    }

    @Test
    fun once_a_server_is_saved_the_app_is_closed_as_its_platform_can() = eachScreen(
        AppClosing.entries.map { Drawn(it.name) { DrawnStockroom(StockroomSample.ServerSaved, it, actions::add) } }
    ) { screen ->
        actions.clear()
        onPantrixNode("Alert", "saved", scope = "stockroom").assertIsDisplayed()
        val words = when (AppClosing.valueOf(screen.name)) {
            AppClosing.Closes -> "Close Raf"
            AppClosing.BeginsAgain -> "Open Raf again"
            AppClosing.LeftToPerson -> "Done"
        }
        onNodeWithText(words).performClick()
        assertEquals(listOf<Action>(Action.CloseApp), actions.toList())
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state_or_window() = assertNothingFound(
        StockroomSample.entries.map { drawn(it) } +
            listOf(BoardWindow.Desktop, BoardWindow.DuoOnATable, BoardWindow.PhoneOnItsSide)
                .map { drawn(StockroomSample.Set, it) }
    )
}
