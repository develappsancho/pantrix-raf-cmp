package com.pantrixapp.raf.feature.signin.pages.signin.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.BackSquare
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.chipColors
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Action
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.Effect
import com.pantrixapp.raf.feature.signin.pages.signin.SignInContract.State
import com.pantrixapp.raf.feature.signin.pages.signin.views.components.Customers
import com.pantrixapp.raf.feature.signin.pages.signin.views.components.EnterButton
import com.pantrixapp.raf.feature.signin.signInWords
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.chip.PantrixChip
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun SignInScreen(state: State, onAction: (Action) -> Unit) {
    TestScope("sign_in") {
        val page = Page(state, onAction, pageEdges(), narrowFoot(PantrixTheme.spacing.md))
        when (SignInArrangement.of(PantrixTheme.window)) {
            SignInArrangement.Narrow -> page.Narrow()
            SignInArrangement.Column -> page.InAColumn()
            SignInArrangement.Beside -> page.Beside()
            SignInArrangement.Tabletop -> page.Tabletop()
        }
    }
}

/**
 * What each part of the page is drawn from. The room is read once, over the panes: inside one the window is the pane.
 *
 * @property foot The room under the button at the foot of the page.
 */
private class Page(val state: State, val onAction: (Action) -> Unit, val edges: PageEdges, val foot: Dp) {
    val margin: Dp get() = edges.margin
    val top: Dp get() = edges.top
}

// The arrangements

@Composable
private fun Page.Narrow() {
    Column(Modifier.fillMaxSize()) {
        Head(insideBars(margin, top, reachesBottom = false, end = edges.end))
        Scrolled(Modifier.weight(1f), insideBars(margin, reachesTop = false, reachesBottom = false, end = edges.end)) {
            Question(Modifier.padding(top = PantrixTheme.spacing.sm))
            Customers(state, onAction)
        }
        Enter(insideBars(margin, PantrixTheme.spacing.md, foot, reachesTop = false, end = edges.end))
    }
}

@Composable
private fun Page.InAColumn() {
    Column(Modifier.fillMaxSize()) {
        Head(insideBars(margin, top, margin, reachesBottom = false))
        Scrolled(Modifier.weight(1f), insideBars(margin, reachesTop = false)) {
            Question()
            Customers(state, onAction)
            EnterButton(state, onAction)
        }
    }
}

@Composable
private fun Page.Beside() {
    if (PantrixTheme.window.posture.isBook) {
        PantrixTwoPane(
            first = { Asking(reachesEnd = false) },
            second = { Answering(reachesTop = true, reachesStart = false) },
            modifier = Modifier.fillMaxSize(),
            gap = 0.dp
        )
    } else {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { Asking(reachesEnd = false) }
            Box(Modifier.weight(1f)) { Answering(reachesTop = true, reachesStart = false) }
        }
    }
}

@Composable
private fun Page.Tabletop() {
    PantrixTabletopLayout(
        content = { Asking(reachesBottom = false) },
        controls = { Answering(reachesTop = false) },
        modifier = Modifier.fillMaxSize()
    )
}

/** The question in a half of its own. */
@Composable
private fun Page.Asking(reachesEnd: Boolean = true, reachesBottom: Boolean = true) {
    Column(Modifier.fillMaxSize()) {
        Head(insideBars(margin, top, reachesBottom = false, reachesEnd = reachesEnd))
        Scrolled(
            Modifier.weight(1f),
            insideBars(margin, reachesTop = false, reachesBottom = reachesBottom, reachesEnd = reachesEnd)
        ) { Question() }
    }
}

/** The customers in a half of their own. */
@Composable
private fun Page.Answering(reachesTop: Boolean, reachesStart: Boolean = true) {
    Column(Modifier.fillMaxSize()) {
        Scrolled(
            Modifier.weight(1f),
            insideBars(margin, reachesTop = reachesTop, reachesBottom = false, reachesStart = reachesStart)
        ) { Customers(state, onAction) }
        Enter(
            insideBars(
                margin,
                PantrixTheme.spacing.md,
                PantrixTheme.spacing.md,
                reachesTop = false,
                reachesStart = reachesStart
            )
        )
    }
}

// Its parts

/** @param room What the parts keep from the edges, inside what scrolls. */
@Composable
private fun Scrolled(modifier: Modifier, room: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(room),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = Widest).padding(vertical = PantrixTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xxl),
            content = content
        )
    }
}

/** The way back, and the way into the shop with no customer. */
@Composable
private fun Page.Head(room: PaddingValues) {
    Row(
        Modifier.fillMaxWidth().padding(room).heightIn(min = SquareSize),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackSquare({ onAction(Action.Open(Effect.Back)) })
        PantrixChip(
            signInWords.current.guest,
            onClick = { onAction(Action.Open(Effect.Shop)) },
            colors = chipColors(),
            tagKey = "guest"
        )
    }
}

@Composable
private fun Question(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(
            signInWords.current.who,
            style = type.headline,
            role = TextRole.Heading(level = 1)
        )
        PantrixText(
            signInWords.current.words,
            style = type.body,
            color = PantrixTheme.colors.textSecondary
        )
    }
}

@Composable
private fun Page.Enter(room: PaddingValues) {
    Box(Modifier.fillMaxWidth().padding(room), contentAlignment = Alignment.Center) {
        EnterButton(state, onAction, Modifier.widthIn(max = Widest))
    }
}

/** Rows wider than this are hard to read from one end to the other. */
private val Widest = 480.dp
