package com.pantrixapp.raf.feature.account.pages.account.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.pantrixapp.raf.core.designsystem.parts.BesidePane
import com.pantrixapp.raf.core.designsystem.parts.MeasuredList
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.measuredTitle
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.account.accountWords
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Action
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Effect
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.Pane
import com.pantrixapp.raf.feature.account.pages.account.AccountContract.State
import com.pantrixapp.raf.feature.account.pages.account.views.components.AccountQuestions
import com.pantrixapp.raf.feature.account.pages.account.views.components.AccountRows
import com.pantrixapp.raf.feature.account.pages.account.views.components.AccountSheets
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param cards The saved cards, where they stand beside the page.
 */
@Composable
internal fun AccountScreen(state: State, onAction: (Action) -> Unit, cards: @Composable () -> Unit) {
    val arrangement = AccountArrangement.of(PantrixTheme.window)
    val page = Page(state, onAction, pageEdges(), hasPane = arrangement != AccountArrangement.Alone)
    TestScope("account") {
        when (arrangement) {
            AccountArrangement.Alone -> page.Rows(page.edges.margin, end = page.edges.end)

            AccountArrangement.BesidePane -> BesidePane(
                page = { page.Rows(page.edges.marginBesidePane, reachesEnd = false) },
                pane = { page.Beside(cards = cards) }
            )

            AccountArrangement.Tabletop -> page.Tabletop { page.Beside(isOverFold = true, cards) }
        }
        AccountSheets(state, onAction)
        AccountQuestions(state, onAction)
    }
}

/**
 * What each part of the page is drawn from.
 *
 * @property hasPane Whether what a row leads to stands beside the page.
 */
private class Page(val state: State, val onAction: (Action) -> Unit, val edges: PageEdges, val hasPane: Boolean)

// The arrangements

@Composable
private fun Page.Tabletop(pane: @Composable () -> Unit) {
    PantrixTabletopLayout(
        content = { pane() },
        controls = { Rows(edges.margin, reachesTop = false) },
        modifier = Modifier.fillMaxSize()
    )
}

// Its parts

/** The title, and under it who is in the shop and what can be set. */
@Composable
private fun Page.Rows(margin: Dp, reachesTop: Boolean = true, reachesEnd: Boolean = true, end: Dp = margin) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Title(
            Modifier
                .padding(
                    insideBars(
                        margin,
                        edges.top,
                        reachesTop = reachesTop,
                        reachesBottom = false,
                        reachesEnd = reachesEnd,
                        end = end
                    )
                )
                .widthIn(max = Widest)
        )
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    insideBars(
                        margin,
                        PantrixTheme.spacing.lg,
                        PantrixTheme.spacing.lg,
                        reachesTop = false,
                        reachesEnd = reachesEnd,
                        end = end
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { AccountRows(state, hasPane, onAction, Modifier.widthIn(max = Widest)) }
    }
}

@Composable
private fun Page.Title(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = SquareSize), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(
            accountWords.current.account,
            Modifier.weight(1f),
            style = type.headline,
            role = TextRole.Heading(level = 1)
        )
        if (edges.hasStockroom || edges.isShort) StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })
    }
}

/**
 * What a row leads to, in its place beside the page. A guest has no cards to look at.
 *
 * @param isOverFold Whether it lies over a fold, and not at the page's end.
 */
@Composable
private fun Page.Beside(isOverFold: Boolean = false, cards: @Composable () -> Unit) {
    if (state.pane == Pane.Cards && !state.isGuest) return cards()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                insideBars(
                    edges.margin,
                    edges.top,
                    edges.margin,
                    reachesBottom = !isOverFold,
                    reachesStart = isOverFold
                )
            ),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        Box(Modifier.heightIn(min = SquareSize), contentAlignment = Alignment.CenterStart) {
            PantrixText(measuredTitle(), style = type.title, role = TextRole.Heading(level = 2))
        }
        MeasuredList(isCarded = true, Modifier.widthIn(max = WidestPane))
    }
}

/** Rows wider than this are hard to read from one end to the other. */
private val Widest = 640.dp
private val WidestPane = 560.dp
