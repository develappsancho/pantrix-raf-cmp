package com.pantrixapp.raf.feature.search.pages.search.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.parts.BackSquare
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.OlderShelfNotice
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.ProductGrid
import com.pantrixapp.raf.core.designsystem.parts.SearchField
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.overKeyboard
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.domain.Origin
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Action
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Effect
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Phase
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.State
import com.pantrixapp.raf.feature.search.pages.search.views.components.CountLine
import com.pantrixapp.raf.feature.search.pages.search.views.components.LineHeight
import com.pantrixapp.raf.feature.search.pages.search.views.components.NotSearched
import com.pantrixapp.raf.feature.search.pages.search.views.components.NothingFound
import com.pantrixapp.raf.feature.search.pages.search.views.components.Recents
import com.pantrixapp.raf.feature.search.pages.search.views.components.Shelves
import com.pantrixapp.raf.feature.search.pages.search.views.components.Suggestions
import com.pantrixapp.raf.feature.search.pages.search.views.components.WaitingLine
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.foundation.adaptive.PantrixWindow
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param isAskedToType Whether someone came here to type.
 * @param onAnswered Called as the field has the keyboard for it.
 */
@Composable
internal fun SearchScreen(
    state: State,
    onAction: (Action) -> Unit,
    isAskedToType: Boolean = false,
    onAnswered: () -> Unit = {}
) {
    TestScope("search") {
        val focus = remember { FocusRequester() }
        LaunchedEffect(isAskedToType) {
            if (!isAskedToType) return@LaunchedEffect
            focus.requestFocus()
            onAnswered()
        }
        val page = Page(state, onAction, focus, PantrixTheme.window, pageEdges())
        Box(Modifier.fillMaxSize().overKeyboard()) {
            when (SearchArrangement.of(PantrixTheme.window)) {
                SearchArrangement.Narrow, SearchArrangement.Wide -> Column {
                    page.FieldRow()
                    page.Found { page.Idle() }
                }

                SearchArrangement.Book -> PantrixTwoPane(
                    first = {
                        Column {
                            page.FieldRow(reachesEnd = false)
                            page.Found(reachesEnd = false) { page.RecentsAlone() }
                        }
                    },
                    second = {
                        // Its title stands on the field's line.
                        page.Scrolled(top = page.edges.top, reachesTop = true, reachesStart = false) {
                            Shelves(state, onAction, titleHeight = 44.dp)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    gap = 0.dp
                )

                SearchArrangement.Tabletop -> PantrixTabletopLayout(
                    content = {
                        Column {
                            page.FieldRow()
                            page.Found(reachesBottom = false) { page.RecentsAlone() }
                        }
                    },
                    controls = { page.Scrolled { Shelves(state, onAction) } },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * What each part of the page is drawn from. What the window says of it is read once, over the panes: inside one the
 * window is the pane.
 */
private class Page(
    val state: State,
    val onAction: (Action) -> Unit,
    val focus: FocusRequester,
    val window: PantrixWindow,
    val edges: PageEdges
) {
    /** Whether the window is a wide one and taller than it is wide. */
    val isUpright: Boolean get() = !window.isNarrow && window.size.height > window.size.width

    /** The page's room at its sides, with that of the bars it reaches. */
    @Composable
    fun room(
        top: Dp = 0.dp,
        bottom: Dp = 0.dp,
        reachesTop: Boolean = false,
        reachesBottom: Boolean = true,
        reachesStart: Boolean = true,
        reachesEnd: Boolean = true
    ): PaddingValues = insideBars(
        top = top,
        bottom = bottom,
        reachesTop = reachesTop,
        reachesBottom = reachesBottom,
        reachesStart = reachesStart,
        reachesEnd = reachesEnd,
        start = edges.margin,
        end = edges.end
    )
}

// The page

@Composable
private fun Page.FieldRow(reachesEnd: Boolean = true) {
    val search = rememberSearch()
    Row(
        Modifier
            .fillMaxWidth()
            .padding(room(edges.top, reachesTop = true, reachesBottom = false, reachesEnd = reachesEnd)),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // A wider window has its places beside the page.
        if (window.isNarrow) BackSquare({ onAction(Action.Open(Effect.Back)) })
        SearchField(
            query = state.query,
            onQueryChange = { onAction(Action.Type(it)) },
            onSearch = { search(Action.Search) },
            modifier = Modifier.weight(1f, fill = false).widthIn(max = Widest).focusRequester(focus)
        )
    }
}

/** Asks for something, and takes the keyboard away: the answer has the room then. */
@Composable
private fun Page.rememberSearch(): (Action) -> Unit {
    val focusManager = LocalFocusManager.current
    return { ask ->
        focusManager.clearFocus()
        onAction(ask)
    }
}

@Composable
private fun Page.Scrolled(
    top: Dp = PantrixTheme.spacing.xl,
    reachesTop: Boolean = false,
    reachesBottom: Boolean = true,
    reachesStart: Boolean = true,
    reachesEnd: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                room(top, bottom = PantrixTheme.spacing.xl, reachesTop, reachesBottom, reachesStart, reachesEnd)
            )
    ) { content() }
}

/** What stands under the field. Before anything is typed it is what the arrangement has there. */
@Composable
private fun Page.Found(reachesBottom: Boolean = true, reachesEnd: Boolean = true, idle: @Composable () -> Unit) {
    val search = rememberSearch()
    when (val phase = state.phase) {
        Phase.Idle -> Scrolled(reachesBottom = reachesBottom, reachesEnd = reachesEnd) { idle() }

        is Phase.Typing -> Scrolled(reachesBottom = reachesBottom, reachesEnd = reachesEnd) {
            Suggestions(
                phase.words,
                phase.products,
                onOpen = { onAction(Action.Open(Effect.Product(it))) },
                onAll = { search(Action.Search) },
                Modifier.widthIn(max = Widest)
            )
        }

        is Phase.Answered -> Answer(phase.words, reachesBottom, reachesEnd)
    }
}

// Before anything is typed

@Composable
private fun Page.Idle() {
    val hasRecents = state.recents.isNotEmpty()
    if (!window.isNarrow && window.widthClass >= WindowWidthClass.Expanded && hasRecents) {
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xxl)) {
            RecentsAlone(Modifier.weight(1f))
            Shelves(state, onAction, Modifier.weight(1f), titleHeight = LineHeight)
        }
    } else {
        Column(
            Modifier.widthIn(max = Widest),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
        ) {
            if (hasRecents) RecentsAlone()
            Shelves(state, onAction)
        }
    }
}

@Composable
private fun Page.RecentsAlone(modifier: Modifier = Modifier) {
    val search = rememberSearch()
    if (state.recents.isEmpty()) return
    Recents(
        state.recents,
        onSearch = { search(Action.SearchAgain(it)) },
        onClear = { onAction(Action.ClearRecents) },
        modifier
    )
}

// What was found

@Composable
private fun Page.Answer(words: SearchWords, reachesBottom: Boolean, reachesEnd: Boolean) {
    val open = { id: ProductId -> onAction(Action.Open(Effect.Product(id))) }
    when (val found = state.found) {
        LoadState.Loading -> Grid(null, open, reachesBottom, reachesEnd) { WaitingLine(state.isSlow) }

        is LoadState.Failed -> Alone(reachesBottom, reachesEnd) { NotSearched { onAction(Action.Search) } }

        is LoadState.Loaded -> {
            val (products, source) = found.value
            if (products.isEmpty()) {
                Alone(reachesBottom, reachesEnd) {
                    NothingFound(words) { onAction(Action.Open(Effect.Catalog(category = null))) }
                }
            } else {
                Grid(products, open, reachesBottom, reachesEnd) {
                    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
                        if (source is Origin.Device) OlderShelfNotice(source.why)
                        CountLine(products.size)
                    }
                }
            }
        }
    }
}

@Composable
private fun Page.Grid(
    products: List<Product>?,
    onOpen: (ProductId) -> Unit,
    reachesBottom: Boolean,
    reachesEnd: Boolean,
    over: @Composable () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // As many in a row as in the list of the same window.
        val least = if (isUpright) 200.dp else 150.dp
        val columns = when {
            window.isNarrow || window.posture.isBook -> 2
            else -> maxOf(3, ((maxWidth - edges.margin * 2 + GridGap) / (least + GridGap)).toInt())
        }
        ProductGrid(
            products = products,
            columns = columns,
            height = when {
                window.hasColumn -> 148.dp
                window.isNarrow -> 158.dp
                isUpright -> 196.dp
                else -> 150.dp
            },
            onOpen = onOpen,
            modifier = Modifier.fillMaxSize(),
            contentPadding = room(
                PantrixTheme.spacing.xl,
                PantrixTheme.spacing.xl,
                reachesBottom = reachesBottom,
                reachesEnd = reachesEnd
            ),
            over = over
        )
    }
}

@Composable
private fun Page.Alone(reachesBottom: Boolean, reachesEnd: Boolean, message: @Composable () -> Unit) {
    FillingPage(
        least = 380.dp,
        spacing = 0.dp,
        contentPadding = room(reachesBottom = reachesBottom, reachesEnd = reachesEnd),
        content = message
    )
}

/** Lines wider than this are hard to read from one end to the other. */
private val Widest = 640.dp
private val GridGap = 14.dp
