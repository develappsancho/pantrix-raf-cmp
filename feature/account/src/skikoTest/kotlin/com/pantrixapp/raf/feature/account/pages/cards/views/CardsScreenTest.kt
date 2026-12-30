package com.pantrixapp.raf.feature.account.pages.cards.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.pantrixapp.raf.core.testing.Drawn
import com.pantrixapp.raf.core.testing.assertNothingFound
import com.pantrixapp.raf.core.testing.eachScreen
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Action
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CardsScreenTest {
    private val actions = mutableListOf<Action>()

    private fun page(sample: CardsSample, isBesideAccount: Boolean = false) =
        Drawn(sample.label) { CardsScreen(sample.state, actions::add, isBesideAccount) }

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "cards")

    @Test
    fun each_press_is_told() = eachScreen(listOf(page(CardsSample.Known), page(CardsSample.Deleting))) { screen ->
        actions.clear()
        if (screen.name == CardsSample.Known.label) {
            onNodeWithText("Good until 12 / 30, turned down").assertIsDisplayed()
            node("IconButton", "delete_1200").performClick()
            node("Button", "add").performClick()
            node("IconButton", "back").performClick()
            assertEquals(listOf(Action.AskToDelete(sampleCard), Action.Write, Action.Back), actions.toList())
        } else {
            node("Button", "delete_card_no").performClick()
            node("Button", "delete_card_yes").performClick()
            assertEquals(listOf(Action.Keep, Action.Delete), actions.toList())
        }
    }

    @Test
    fun a_written_card_is_kept() = eachScreen(listOf(page(CardsSample.Adding), page(CardsSample.Faults))) { screen ->
        if (screen.name == CardsSample.Adding.label) {
            node("FilledSecureTextField", "card_code").performTextReplacement("12")
            waitForIdle()
            node("Button", "save").performClick()
            val told = listOf(Action.SetDraft(TestCard.Ready.copy(code = "12")), Action.Save)
            assertEquals(told, actions.toList())
        } else {
            onNodeWithText("It is over").assertIsDisplayed()
        }
    }

    @Test
    fun beside_the_account_there_is_no_way_back_but_out_of_the_form() = eachScreen(
        listOf(page(CardsSample.Known, isBesideAccount = true), page(CardsSample.Adding, isBesideAccount = true))
    ) { screen ->
        if (screen.name == CardsSample.Known.label) {
            node("IconButton", "back").assertDoesNotExist()
        } else {
            node("IconButton", "back").performClick()
            assertEquals(listOf<Action>(Action.Back), actions.toList())
        }
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() = assertNothingFound(CardsSample.entries.map { page(it) })
}
