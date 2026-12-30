package com.pantrixapp.raf.feature.signin.pages.signin.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.pantrixapp.raf.core.designsystem.preview.BoardWindow
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Action
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Effect
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.State
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SignInScreenTest {
    private val actions = mutableListOf<Action>()

    private fun page(sample: SignInSample, window: BoardWindow = BoardWindow.Phone) =
        Drawn(sample.label, window) { SignInScreen(sample.state, actions::add) }

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "sign_in")

    @Test
    fun the_page_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to SignInArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to SignInArrangement.Beside,
            BoardWindow.DuoClosed to SignInArrangement.Narrow,
            BoardWindow.DuoOpen to SignInArrangement.Beside,
            BoardWindow.DuoUpright to SignInArrangement.Column,
            BoardWindow.DuoAsABook to SignInArrangement.Beside,
            BoardWindow.DuoOnATable to SignInArrangement.Tabletop,
            BoardWindow.FoldClosed to SignInArrangement.Narrow,
            BoardWindow.FoldOpen to SignInArrangement.Beside,
            BoardWindow.FoldUpright to SignInArrangement.Column,
            BoardWindow.FoldAsABook to SignInArrangement.Beside,
            BoardWindow.FoldOnATable to SignInArrangement.Tabletop,
            BoardWindow.TabletUpright to SignInArrangement.Column,
            BoardWindow.TabletOnItsSide to SignInArrangement.Beside,
            BoardWindow.Desktop to SignInArrangement.Column,
            BoardWindow.Web to SignInArrangement.Column
        )
        assertEquals(expected, BoardWindow.entries.associateWith { SignInArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told_in_every_window() = eachScreen(
        BoardWindow.entries.map { page(SignInSample.Choosing, it) }
    ) {
        actions.clear()
        node("Card", "customer_1").assertIsSelected()
        node("Card", "customer_2").assertIsNotSelected().performClick()
        runCatching { node("Button", "enter").performScrollTo() }
        node("Button", "enter").performClick()
        node("Chip", "guest").performClick()
        node("IconButton", "back").performClick()
        val told = listOf(Action.Choose(2), Action.Enter, Action.Open(Effect.Shop), Action.Open(Effect.Back))
        assertEquals(told, actions.toList())
    }

    @Test
    fun the_button_says_what_it_does_and_why_it_did_not_succeed_stands_over_it() = eachScreen(
        SignInSample.entries.map { page(it) } + Drawn("Empty") { SignInScreen(State(), actions::add) }
    ) { screen ->
        actions.clear()
        when (screen.name) {
            SignInSample.Choosing.label -> onNodeWithText("Come in as Emily").assertIsDisplayed()

            SignInSample.Entering.label -> {
                onNodeWithText("Signing in").assertIsDisplayed()
                node("Button", "enter").performClick()
                assertEquals(emptyList(), actions.toList(), "it is busy")
            }

            SignInSample.Failed.label -> {
                onNodeWithText("The server is not answering now", substring = true).assertIsDisplayed()
                onNodeWithText("Try again").performClick()
                assertEquals(listOf<Action>(Action.Enter), actions.toList())
            }

            SignInSample.Offline.label ->
                onNodeWithText("Signing in needs the internet", substring = true).assertIsDisplayed()

            else -> node("Button", "enter").assertIsNotEnabled()
        }
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state_or_window() = assertNothingFound(
        SignInSample.entries.map { page(it) } + BoardWindow.entries.map { page(SignInSample.Choosing, it) }
    )
}
