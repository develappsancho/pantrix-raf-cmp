package com.pantrixapp.raf.feature.account.pages.account.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.core.testing.screenTest
import com.pantrixapp.raf.domain.AppLanguage
import com.pantrixapp.raf.domain.Appearance
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Effect
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Pane
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Sheet
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AccountScreenTest {
    private val actions = mutableListOf<Action>()

    private fun screen(
        sample: AccountSample,
        window: BoardWindow = BoardWindow.Phone,
        test: SkikoComposeUiTest.() -> Unit
    ) = screenTest(window, content = { DrawnAccount(sample, actions::add) }, test = test)

    private fun page(sample: AccountSample, window: BoardWindow = BoardWindow.Phone) =
        Drawn(sample.label, window) { DrawnAccount(sample, actions::add) }

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "account")

    private fun SkikoComposeUiTest.press(component: String, key: String) =
        node(component, key).performScrollTo().performClick()

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to AccountArrangement.Alone,
            BoardWindow.PhoneOnItsSide to AccountArrangement.Alone,
            BoardWindow.DuoClosed to AccountArrangement.Alone,
            BoardWindow.DuoOpen to AccountArrangement.BesidePane,
            BoardWindow.DuoUpright to AccountArrangement.Alone,
            BoardWindow.DuoAsABook to AccountArrangement.BesidePane,
            BoardWindow.DuoOnATable to AccountArrangement.Tabletop,
            BoardWindow.FoldClosed to AccountArrangement.Alone,
            BoardWindow.FoldOpen to AccountArrangement.BesidePane,
            BoardWindow.FoldUpright to AccountArrangement.Alone,
            BoardWindow.FoldAsABook to AccountArrangement.BesidePane,
            BoardWindow.FoldOnATable to AccountArrangement.Tabletop,
            BoardWindow.TabletUpright to AccountArrangement.Alone,
            BoardWindow.TabletOnItsSide to AccountArrangement.BesidePane,
            BoardWindow.Desktop to AccountArrangement.BesidePane,
            BoardWindow.Web to AccountArrangement.BesidePane
        )
        assertEquals(expected, BoardWindow.entries.associateWith { AccountArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() = screen(AccountSample.SignedIn) {
        onNodeWithText("Sample customer, 3 orders").assertIsDisplayed()
        node("SwitchButton", "measuring").assertIsOn()
        press("SwitchButton", "measuring")
        press("ListItem", "measured")
        press("ListItem", "cards")
        press("ListItem", "language")
        press("ListItem", "appearance")
        press("ListItem", "sign_out")
        node("IconButton", "stockroom").performClick()
        val told = listOf(
            Action.SetMeasuring(false),
            Action.OpenSheet(Sheet.Measured),
            Action.Open(Effect.Cards),
            Action.OpenSheet(Sheet.Language(AppLanguage.English)),
            Action.OpenSheet(Sheet.Look(Appearance.Light)),
            Action.AskToSignOut,
            Action.Open(Effect.Stockroom)
        )
        assertEquals(told, actions.toList())
    }

    @Test
    fun what_a_row_leads_to_stands_beside_the_page_where_there_is_room_for_it() = eachScreen(
        listOf(page(AccountSample.SignedIn, BoardWindow.Desktop), page(AccountSample.Cards, BoardWindow.DuoOpen))
    ) { screen ->
        val measured = onNodeWithText("The pages you open")
        if (screen.window == BoardWindow.Desktop) {
            measured.assertIsDisplayed()
            press("ListItem", "cards")
            press("ListItem", "measured")
            val told = listOf<Action>(Action.ShowPane(Pane.Cards), Action.ShowPane(Pane.Measured))
            assertEquals(told, actions.toList())
        } else {
            onNodeWithText("On this device alone").assertIsDisplayed()
            measured.assertDoesNotExist()
        }
    }

    @Test
    fun a_guest_is_shown_the_way_in_and_nothing_that_is_a_customers() = screen(AccountSample.Guest) {
        node("ListItem", "cards").assertDoesNotExist()
        node("ListItem", "sign_out").assertDoesNotExist()
        node("Button", "sign_in").performClick()
        assertEquals(listOf<Action>(Action.Open(Effect.SignIn)), actions.toList())
    }

    @Test
    fun a_language_and_an_appearance_are_chosen_in_their_sheets_and_then_taken() = eachScreen(
        listOf(page(AccountSample.Languages), page(AccountSample.Looks), page(AccountSample.Measured))
    ) { screen ->
        actions.clear()
        when (screen.name) {
            AccountSample.Languages.label -> {
                node("ListItem", "language_en").assertIsSelected()
                node("ListItem", "language_ar").performClick()
                node("Button", "done").performClick()
                val told = listOf(Action.Draft(Sheet.Language(AppLanguage.Arabic)), Action.TakeDraft)
                assertEquals(told, actions.toList())
            }

            AccountSample.Looks.label -> {
                node("ListItem", "appearance_light").assertIsSelected()
                node("ListItem", "appearance_dark").performClick()
                node("Button", "done").performClick()
                assertEquals(listOf(Action.Draft(Sheet.Look(Appearance.Dark)), Action.TakeDraft), actions.toList())
            }

            else -> {
                onNodeWithText("They are masked in requests").assertIsDisplayed()
                node("Button", "done").performClick()
                assertEquals(listOf<Action>(Action.CloseSheet), actions.toList())
            }
        }
    }

    @Test
    fun each_question_has_two_answers() = eachScreen(
        listOf(page(AccountSample.SigningOut), page(AccountSample.Stopping))
    ) { screen ->
        actions.clear()
        val question = if (screen.name == AccountSample.SigningOut.label) "sign_out" else "stop_measuring"
        node("Button", "${question}_no").performClick()
        node("Button", "${question}_yes").performClick()
        assertEquals(listOf(Action.CloseQuestion, Action.Agree), actions.toList())
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(AccountSample.entries.map { page(it) })

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() = assertNothingFound(
        BoardWindow.entries.flatMap { listOf(page(AccountSample.SignedIn, it), page(AccountSample.Cards, it)) }
    )
}
