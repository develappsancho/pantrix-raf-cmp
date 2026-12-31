package com.pantrixapp.raf.feature.account.pages.consent.views

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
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
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Action
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import com.pantrixui.testing.onPantrixNode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ConsentScreenTest {
    private val actions = mutableListOf<Action>()

    private fun SkikoComposeUiTest.node(component: String, key: String) =
        onPantrixNode(component, key, scope = "consent")

    @Test
    fun the_question_is_laid_out_by_its_window() {
        val expected = mapOf(
            BoardWindow.Phone to ConsentArrangement.Narrow,
            BoardWindow.PhoneOnItsSide to ConsentArrangement.Beside,
            BoardWindow.DuoClosed to ConsentArrangement.Narrow,
            BoardWindow.DuoOpen to ConsentArrangement.Beside,
            BoardWindow.DuoUpright to ConsentArrangement.Column,
            BoardWindow.DuoAsABook to ConsentArrangement.Beside,
            BoardWindow.DuoOnATable to ConsentArrangement.Tabletop,
            BoardWindow.FoldClosed to ConsentArrangement.Narrow,
            BoardWindow.FoldOpen to ConsentArrangement.Beside,
            BoardWindow.FoldUpright to ConsentArrangement.Column,
            BoardWindow.FoldAsABook to ConsentArrangement.Beside,
            BoardWindow.FoldOnATable to ConsentArrangement.Tabletop,
            BoardWindow.TabletUpright to ConsentArrangement.Column,
            BoardWindow.TabletOnItsSide to ConsentArrangement.Beside,
            BoardWindow.Desktop to ConsentArrangement.Column,
            BoardWindow.Web to ConsentArrangement.Column
        )
        assertEquals(expected, BoardWindow.entries.associateWith { ConsentArrangement.of(it.window(Density(1f))) })
    }

    @Test
    fun each_press_is_told() =
        screenTest(content = { ConsentScreen(ConsentSample.Asking.state, actions::add) }) {
            onNodeWithText("May we measure how Raf runs?").assertIsDisplayed()
            node("Chip", "language").performClick()
            node("ListItem", "measured").performScrollTo().performClick()
            node("ListItem", "unmeasured").performScrollTo().performClick()
            node("Button", "deny").performClick()
            node("Button", "allow").performClick()
            val expected = listOf(
                Action.OpenSheet(Sheet.Language(AppLanguage.English)),
                Action.OpenSheet(Sheet.Measured),
                Action.OpenSheet(Sheet.Measured),
                Action.Answer(isAllowed = false),
                Action.Answer(isAllowed = true)
            )
            assertEquals(expected, actions)
        }

    @Test
    fun both_answers_are_in_sight_in_every_window() = eachScreen(
        BoardWindow.entries.filter { ConsentArrangement.of(it.window(Density(1f))) != ConsentArrangement.Column }
            .map { window -> Drawn("Asking", window) { ConsentScreen(ConsentSample.Asking.state, actions::add) } }
    ) {
        node("Button", "deny").assertIsDisplayed()
        node("Button", "allow").assertIsDisplayed()
    }

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_state() =
        assertNothingFound(ConsentSample.entries.map { Drawn(it.label) { ConsentScreen(it.state, actions::add) } })

    @Test
    fun pantrix_ui_finds_nothing_wrong_in_any_window() = assertNothingFound(
        BoardWindow.entries.map { Drawn("Asking", it) { ConsentScreen(ConsentSample.Asking.state, actions::add) } }
    )
}
