package com.pantrixapp.raf.feature.stockroom.pages.stockroom.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.Answer
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.RafQuestion
import com.pantrixapp.raf.core.designsystem.parts.SquareButton
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.AppClosing
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Action
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.Page
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.StockroomContract.State
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.ScenarioList
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.ScenarioSteps
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.ServerForm
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.playWords
import com.pantrixapp.raf.feature.stockroom.pages.stockroom.views.components.title
import com.pantrixapp.raf.feature.stockroom.stockroomWords
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the stockroom draws of a state. It has the room of the sheet it stands in, clear of the system's bars.
 *
 * @param closing How the app is closed from within.
 * @param isAtTheSide Whether it stands at the window's side. The panel has a head of its own then.
 */
@Composable
internal fun StockroomScreen(
    state: State,
    onAction: (Action) -> Unit,
    closing: AppClosing,
    isAtTheSide: Boolean = false
) {
    val name = stockroomWords.current.stockroom
    TestScope("stockroom") {
        Column(
            Modifier
                .fillMaxSize()
                .background(PantrixTheme.colors.background)
                .imePadding()
                .backWithEscape(state.page, onAction)
                .semantics { paneTitle = name }
        ) {
            val isList = state.page == Page.Scenarios
            val sides = Modifier.padding(horizontal = PantrixTheme.spacing.xl)
            if (!isAtTheSide || !isList) {
                Head(state.page, onAction, sides.padding(top = PantrixTheme.spacing.md))
            }
            // Each page begins at its top.
            key(state.page) {
                val top = when {
                    !isList -> 16.dp

                    // Under its own head the panel keeps 8 already.
                    isAtTheSide -> 6.dp

                    else -> 14.dp
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .then(sides)
                        .padding(top = top, bottom = 14.dp),
                    // The drawing sets what can be set closer together than what is told of it.
                    verticalArrangement = Arrangement.spacedBy(if (isList) 14.dp else 20.dp)
                ) {
                    when (state.page) {
                        Page.Scenarios -> ScenarioList(state, onAction)
                        is Page.One -> ScenarioSteps(state.page.scenario, state.customerId)
                        Page.Server -> ServerForm(state, onAction)
                    }
                }
            }
            if (isList) PantrixHorizontalDivider()
            Foot(state, onAction, closing, sides.padding(vertical = if (isList) 14.dp else 12.dp))
        }
        ClearQuestion(state, onAction)
    }
}

/**
 * The sheet closes with Escape: a page of the stockroom is gone back from first.
 *
 * What was pressed goes with the page it was on, and with it the keyboard: it is given to the stockroom itself, for the
 * keys to be heard on the next page too. A field does not take it, which would open a phone's keyboard.
 */
@Composable
private fun Modifier.backWithEscape(page: Page, onAction: (Action) -> Unit): Modifier {
    val focus = remember { FocusRequester() }
    var last by remember { mutableStateOf(page) }
    LaunchedEffect(page) {
        if (page != last) focus.requestFocus()
        last = page
    }
    return onKeyEvent { event ->
        val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        (isEscape && page != Page.Scenarios).also { if (it) onAction(Action.Back) }
    }.focusRequester(focus).focusTarget()
}

@Composable
private fun Head(page: Page, onAction: (Action) -> Unit, modifier: Modifier) {
    val words = stockroomWords.current
    if (page != Page.Scenarios) {
        val title = if (page is Page.One) page.scenario.title() else words.connect
        PageHead(title, onBack = { onAction(Action.Back) }, modifier)
        return
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = SquareSize),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(words.stockroom, style = type.headline, role = TextRole.Heading(level = 1))
        SquareButton(RafIcons.Close, words.close, { onAction(Action.Close) }, tagKey = "close")
    }
}

@Composable
private fun Foot(state: State, onAction: (Action) -> Unit, closing: AppClosing, modifier: Modifier) {
    when (state.page) {
        Page.Scenarios -> PantrixButton(
            stockroomWords.current.clear,
            { onAction(Action.AskToClear) },
            modifier,
            variant = ButtonVariant.Outline,
            enabled = state.scenarios.isNotEmpty(),
            fullWidth = true,
            style = ButtonStyle(medium = ButtonSizeStyle(height = 48.dp)),
            colors = quietButtonColors(),
            tagKey = "clear"
        )

        is Page.One -> {
            val scenario = state.page.scenario
            MainButton(scenario.playWords(), { onAction(Action.Play(scenario)) }, tagKey = "play", modifier)
        }

        Page.Server -> if (state.isSaved) {
            MainButton(closing.words(), { onAction(Action.CloseApp) }, tagKey = "close_app", modifier)
        } else {
            MainButton(
                stockroomWords.current.save,
                { onAction(Action.Save) },
                tagKey = "save",
                modifier,
                enabled = !state.draft.isEmpty
            )
        }
    }
}

@Composable
@ReadOnlyComposable
private fun AppClosing.words(): String = when (this) {
    AppClosing.Closes -> stockroomWords.current.closeApp
    AppClosing.BeginsAgain -> stockroomWords.current.reopen
    AppClosing.LeftToPerson -> stockroomWords.current.done
}

@Composable
private fun ClearQuestion(state: State, onAction: (Action) -> Unit) {
    val words = stockroomWords.current
    // As it is answered nothing is set any more, and the question is still on its way out.
    val count = rememberLast(state.scenarios.size.takeIf { state.asksToClear }) ?: 0
    RafQuestion(
        visible = state.asksToClear,
        onDismiss = { onAction(Action.Keep) },
        title = words.clearAsk,
        message = words.clearWords(count, PantrixTheme.strings.number(count)),
        icon = RafIcons.Sliders,
        tagKey = "clear",
        first = Answer(words.clear, "clear_yes") { onAction(Action.Clear) },
        second = Answer(words.clearNo, "clear_no") { onAction(Action.Keep) }
    )
}
