package com.pantrixapp.raf.feature.account.pages.cards.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.OnWayBack
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.overKeyboard
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.Action
import com.pantrixapp.raf.feature.account.pages.cards.CardsContract.State
import com.pantrixapp.raf.feature.account.pages.cards.views.components.CardForm
import com.pantrixapp.raf.feature.account.pages.cards.views.components.CardsButton
import com.pantrixapp.raf.feature.account.pages.cards.views.components.DeleteQuestion
import com.pantrixapp.raf.feature.account.pages.cards.views.components.KnownCards
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param isBesideAccount Whether the page stands beside the account.
 */
@Composable
internal fun CardsScreen(state: State, onAction: (Action) -> Unit, isBesideAccount: Boolean = false) {
    TestScope("cards") {
        if (isBesideAccount) BesideAccount(state, onAction) else Alone(state, onAction)
        DeleteQuestion(state.leaving, onAction)
        // The system's own way back leads out of the form first, as the page's does.
        OnWayBack(isHeard = state.draft != null) { onAction(Action.Back) }
    }
}

@Composable
private fun Alone(state: State, onAction: (Action) -> Unit) {
    val edges = pageEdges()
    Column(Modifier.fillMaxSize().overKeyboard()) {
        PageHead(
            title(state),
            onBack = { onAction(Action.Back) },
            Modifier.padding(insideBars(edges.margin, edges.top, reachesBottom = false, end = edges.end))
        )
        Parts(
            state,
            onAction,
            Modifier.weight(1f),
            insideBars(edges.margin, reachesTop = false, reachesBottom = false, end = edges.end)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(
                    insideBars(
                        edges.margin,
                        PantrixTheme.spacing.md,
                        narrowFoot(PantrixTheme.spacing.md),
                        reachesTop = false,
                        end = edges.end
                    )
                ),
            contentAlignment = Alignment.Center
        ) { CardsButton(state, onAction, Modifier.widthIn(max = Widest)) }
    }
}

/** Beside the account the page has the account's margins, and its button right under what it adds to. */
@Composable
private fun BesideAccount(state: State, onAction: (Action) -> Unit) {
    val margin = maxOf(PantrixTheme.layout.margin, PantrixTheme.spacing.xxl)
    Column(Modifier.fillMaxSize().overKeyboard()) {
        val top = Modifier.padding(insideBars(margin, margin, reachesBottom = false, reachesStart = false))
        if (state.draft == null) {
            Box(top.heightIn(min = SquareSize), contentAlignment = Alignment.CenterStart) {
                PantrixText(title(state), style = type.title, role = TextRole.Heading(level = 2))
            }
        } else {
            PageHead(title(state), onBack = { onAction(Action.Back) }, top, isLeading = true)
        }
        Parts(
            state,
            onAction,
            Modifier.weight(1f),
            insideBars(margin, reachesTop = false, reachesStart = false),
            isLeading = true
        ) { CardsButton(state, onAction) }
    }
}

/**
 * The cards, or the one that is written.
 *
 * @param room What they keep from the edges, inside what scrolls.
 * @param isLeading Whether they stand at the start of a page wider than they are.
 * @param button What stands under them and scrolls with them.
 */
@Composable
private fun Parts(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier,
    room: PaddingValues,
    isLeading: Boolean = false,
    button: (@Composable () -> Unit)? = null
) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(room),
        horizontalAlignment = if (isLeading) Alignment.Start else Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = Widest).fillMaxWidth().padding(vertical = PantrixTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
        ) {
            if (state.draft == null) KnownCards(state, onAction) else CardForm(state.draft, state.faults, onAction)
            button?.invoke()
        }
    }
}

@Composable
private fun title(state: State): String =
    if (state.draft == null) accountWords.current.cards else accountWords.current.cardAdd

/** Rows and fields wider than this are hard to read. */
private val Widest = 560.dp
