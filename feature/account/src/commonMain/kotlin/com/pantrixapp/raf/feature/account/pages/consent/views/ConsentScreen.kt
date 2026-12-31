package com.pantrixapp.raf.feature.account.pages.consent.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.RafLogo
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.chipColors
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.feature.account.pages.account.views.components.ownName
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Action
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.Sheet
import com.pantrixapp.raf.feature.account.pages.consent.ConsentContract.State
import com.pantrixapp.raf.feature.account.pages.consent.views.components.Answers
import com.pantrixapp.raf.feature.account.pages.consent.views.components.ConsentSheets
import com.pantrixapp.raf.feature.account.pages.consent.views.components.Question
import com.pantrixapp.raf.feature.account.pages.consent.views.components.QuestionShelf
import com.pantrixapp.raf.feature.account.pages.consent.views.components.WhatItIsAbout
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.chip.PantrixChip
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun ConsentScreen(state: State, onAction: (Action) -> Unit) {
    TestScope("consent") {
        val page = Page(state, onAction, pageEdges(), narrowFoot(PantrixTheme.spacing.md))
        when (ConsentArrangement.of(PantrixTheme.window)) {
            ConsentArrangement.Narrow -> page.Narrow()
            ConsentArrangement.Column -> page.InAColumn()
            ConsentArrangement.Beside -> page.Beside()
            ConsentArrangement.Tabletop -> page.Tabletop()
        }
        ConsentSheets(state, onAction)
    }
}

/**
 * What each part of the page is drawn from. The room is read once, over the panes: inside one the window is the pane.
 *
 * @property foot The room under the answers at the foot of the page.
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
        Scrolled(
            Modifier.weight(1f),
            insideBars(margin, NarrowGap, reachesTop = false, reachesBottom = false, end = edges.end)
        ) {
            QuestionShelf(state.photos, Modifier.fillMaxWidth().height(ShelfHeight))
            Words()
        }
        Foot(insideBars(margin, PantrixTheme.spacing.md, foot, reachesTop = false, end = edges.end))
    }
}

@Composable
private fun Page.InAColumn() {
    Column(Modifier.fillMaxSize()) {
        Head(insideBars(margin, top, margin, reachesBottom = false))
        Scrolled(Modifier.weight(1f), insideBars(margin, bottom = margin, reachesTop = false)) {
            QuestionShelf(state.photos, Modifier.fillMaxWidth().height(ShelfHeight))
            Words()
            Answers(onAction)
        }
    }
}

@Composable
private fun Page.Beside() {
    if (PantrixTheme.window.posture.isBook) {
        PantrixTwoPane(
            first = { Showing(reachesEnd = false) },
            second = { Asking(reachesTop = true, reachesStart = false) },
            modifier = Modifier.fillMaxSize(),
            gap = 0.dp
        )
    } else {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { Showing(reachesEnd = false) }
            Box(Modifier.weight(1f)) { Asking(reachesTop = true, reachesStart = false) }
        }
    }
}

@Composable
private fun Page.Tabletop() {
    PantrixTabletopLayout(
        content = { Showing(reachesBottom = false) },
        controls = { Asking(reachesTop = false) },
        modifier = Modifier.fillMaxSize()
    )
}

/** The shelf in a half of its own. */
@Composable
private fun Page.Showing(reachesEnd: Boolean = true, reachesBottom: Boolean = true) {
    Column(Modifier.fillMaxSize()) {
        Head(insideBars(margin, top, reachesBottom = false, reachesEnd = reachesEnd))
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(
                    insideBars(
                        margin,
                        margin,
                        margin,
                        reachesTop = false,
                        reachesBottom = reachesBottom,
                        reachesEnd = reachesEnd
                    )
                ),
            contentAlignment = Alignment.Center
        ) { QuestionShelf(state.photos, Modifier.widthIn(max = Widest).fillMaxWidth().heightIn(max = Highest)) }
    }
}

/** The question in a half of its own. */
@Composable
private fun Page.Asking(reachesTop: Boolean, reachesStart: Boolean = true) {
    Column(Modifier.fillMaxSize()) {
        Scrolled(
            Modifier.weight(1f),
            insideBars(margin, margin, reachesTop = reachesTop, reachesBottom = false, reachesStart = reachesStart)
        ) { Words() }
        Foot(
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
            Modifier.widthIn(max = Widest),
            verticalArrangement = Arrangement.spacedBy(NarrowGap),
            content = content
        )
    }
}

/** The shop's name, and the language it speaks. */
@Composable
private fun Page.Head(room: PaddingValues) {
    Row(
        Modifier.fillMaxWidth().padding(room).heightIn(min = SquareSize),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RafLogo()
        PantrixChip(
            state.language.ownName,
            onClick = { onAction(Action.OpenSheet(Sheet.Language(state.language))) },
            leadingIcon = RafIcons.Globe,
            colors = chipColors(),
            tagKey = "language"
        )
    }
}

/** What is asked, and what it is about. A row is higher than what is written in it by the half of the drawn gap. */
@Composable
private fun Page.Words() {
    Column(verticalArrangement = Arrangement.spacedBy(NarrowGap - RowRoom)) {
        Question()
        WhatItIsAbout(onAction)
    }
}

@Composable
private fun Page.Foot(room: PaddingValues) {
    Box(Modifier.fillMaxWidth().padding(room), contentAlignment = Alignment.Center) {
        Answers(onAction, Modifier.widthIn(max = Widest))
    }
}

/** What stands between the page's parts. */
private val NarrowGap = 22.dp

/** The room a row has over what is written in it, and under it. */
private val RowRoom = 8.dp

private val ShelfHeight = 244.dp

/** Words wider than this are hard to read from one end to the other. */
private val Widest = 480.dp

/** A shelf that has a half of its own grows no higher: its products would stand lost in it. */
private val Highest = 320.dp
