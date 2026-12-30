package com.pantrixapp.raf.feature.catalog.pages.catalog.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.parts.BackSquare
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.LinkButton
import com.pantrixapp.raf.core.designsystem.parts.OlderShelfNotice
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.ProductGrid
import com.pantrixapp.raf.core.designsystem.parts.PullToRefresh
import com.pantrixapp.raf.core.designsystem.parts.SearchButton
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.parts.widerBy
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.catalog.catalogWords
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Effect
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.CountLine
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.EndOfShelf
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.FilterCard
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.FilterChip
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.FilterSheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.NoneFits
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.NotFetched
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.OrderChip
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.OrderChips
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.OrderSheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.QuickAdd
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.WaitingPane
import com.pantrixapp.raf.feature.catalog.pages.catalog.views.components.shelfTitle
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the page draws of a state.
 *
 * @param chosen The product that was looked at last.
 * @param product Draws a product's page beside the list.
 */
@Composable
internal fun CatalogScreen(
    state: State,
    onAction: (Action) -> Unit,
    chosen: ProductId?,
    product: @Composable (ProductId) -> Unit
) {
    TestScope("catalog") {
        val arrangement = CatalogArrangement.of(PantrixTheme.window)
        val page = Page(state, onAction, pageEdges(), state.besides(arrangement, chosen))
        when (arrangement) {
            CatalogArrangement.Narrow -> page.Narrow()
            CatalogArrangement.Short -> page.Short()
            CatalogArrangement.Upright -> page.Upright()
            CatalogArrangement.BesideProduct -> page.BesideProduct(product)
            CatalogArrangement.BesideFilter -> page.BesideFilter()
            CatalogArrangement.Tabletop -> page.Tabletop()
        }
        OrderSheet(state, onAction)
        FilterSheet(state, onAction)
    }
}

/**
 * What each part of the page is drawn from. What the window says of it is read once, over the panes: inside one the
 * window is the pane.
 *
 * @property besides The product beside the list, or null where none is.
 */
private class Page(
    val state: State,
    val onAction: (Action) -> Unit,
    val edges: PageEdges,
    val besides: ProductId?
) {
    val margin: Dp get() = edges.margin

    /** Whether there is a product to stand beside the list, or one on its way. */
    val hasProducts: Boolean get() = state.shown?.isEmpty() != true && state.products !is LoadState.Failed
}

/** The product beside the list: the one chosen last, or the first where that one is not among them. */
private fun State.besides(arrangement: CatalogArrangement, chosen: ProductId?): ProductId? {
    val shown = shown.takeIf { arrangement.showsProduct } ?: return null
    return (shown.firstOrNull { it.id == chosen } ?: shown.firstOrNull())?.id
}

// The arrangements

@Composable
private fun Page.Narrow() {
    val window = PantrixTheme.window
    val isLow = window.size.height < LowBelow
    val gap = PantrixTheme.spacing.lg
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(insideBars(top = if (isLow) edges.top else 0.dp, reachesBottom = false)),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            val sides = Modifier.padding(start = margin, end = edges.end)
            if (isLow) LowHead(sides) else PhoneHead(sides)
            OrderChips(state, onAction, margin = margin, end = edges.end)
            if (!isLow && state.products !is LoadState.Failed) {
                Row(sides.fillMaxWidth().height(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    CountLine(state, Modifier.weight(1f))
                    FilterLink()
                }
            }
        }
        Goods(columns = 2, height = if (window.hasColumn) 148.dp else 158.dp, top = gap)
    }
}

@Composable
private fun Page.Short() {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(insideBars(margin, top = 18.dp, reachesBottom = false))
                .heightIn(min = SquareSize),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Title(type.title, Modifier.weight(1f))
            OrderChip(state, onAction)
            FilterChip(state, onAction)
            Stockroom()
        }
        Goods(columns = 4, height = 150.dp, top = 14.dp)
    }
}

@Composable
private fun Page.Upright() {
    // As wide as the drawing's in every upright window: a larger one has more of them in a row.
    val columns = maxOf(3, (PantrixTheme.window.size.width / 250.dp).toInt())
    UnderTitle(columns, height = 196.dp)
}

@Composable
private fun Page.BesideProduct(product: @Composable (ProductId) -> Unit) {
    // A second row stands whole in a window as low as an open fold.
    val height = if (PantrixTheme.window.size.height < 650.dp) 126.dp else 138.dp
    when {
        !hasProducts -> UnderTitle(columns = 3, height)

        PantrixTheme.window.posture.isBook -> PantrixTwoPane(
            first = { UnderTitle(columns = 2, height = 142.dp, reachesEnd = false) },
            second = { Pane(product) },
            modifier = Modifier.fillMaxSize(),
            gap = 0.dp
        )

        else -> BoxWithConstraints(Modifier.fillMaxSize()) {
            val beside = minOf(400.dp, maxWidth * 0.46f)
            Row {
                UnderTitle(columns = 3, height, Modifier.weight(1f), reachesEnd = false)
                PantrixVerticalDivider(Modifier.fillMaxHeight())
                Box(Modifier.width(beside).fillMaxHeight()) { Pane(product) }
            }
        }
    }
}

@Composable
private fun Page.BesideFilter() {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(insideBars(margin, top = 32.dp, reachesBottom = false)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Title(type.display, Modifier.weight(1f))
            SearchButton(48.dp, { onAction(Action.Open(Effect.Search)) }, Modifier.widthIn(max = 340.dp))
        }
        Row(
            Modifier.fillMaxWidth().weight(1f).padding(insideBars(margin, reachesTop = false, reachesBottom = false)),
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Box(
                Modifier
                    .width(264.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = PantrixTheme.spacing.xxl)
            ) { FilterCard(state, onAction) }
            BoxWithConstraints(Modifier.weight(1f)) {
                val columns = maxOf(2, ((maxWidth + 14.dp) / 164.dp).toInt())
                Column {
                    Row(
                        Modifier.padding(top = PantrixTheme.spacing.xxl),
                        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OrderChips(state, onAction, Modifier.weight(1f), showsFilter = false)
                        CountLine(state)
                    }
                    Box(Modifier.weight(1f).widerBy(RingRoom)) {
                        Goods(columns, height = 150.dp, top = PantrixTheme.spacing.lg, isInside = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun Page.Tabletop() {
    val columns = if (PantrixTheme.window.widthClass < WindowWidthClass.Expanded) 3 else 5
    PantrixTabletopLayout(
        content = {
            Column(Modifier.padding(insideBars(reachesBottom = false, reachesStart = false, reachesEnd = false))) {
                Goods(columns, height = 150.dp, top = margin, reachesBottom = false)
            }
        },
        controls = {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(insideBars(margin, margin, margin, reachesTop = false)),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Title(type.headline, Modifier.weight(1f))
                    CountLine(state)
                }
                OrderChips(state, onAction, showsFilter = false)
                FilterCard(state, onAction)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

/** The list under its title, in a window with a rail beside it. */
@Composable
private fun Page.UnderTitle(columns: Int, height: Dp, modifier: Modifier = Modifier, reachesEnd: Boolean = true) {
    val gap = 18.dp
    Column(modifier.fillMaxSize()) {
        Column(
            Modifier.padding(insideBars(top = margin, reachesBottom = false, reachesEnd = reachesEnd)),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = margin).heightIn(min = SquareSize),
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Title(type.headline, Modifier.weight(1f))
                FilterLink()
            }
            OrderChips(state, onAction, margin = margin)
        }
        Goods(columns, height, top = gap, reachesEnd = reachesEnd)
    }
}

/** The product beside the list. Another one begins at its top. */
@Composable
private fun Page.Pane(product: @Composable (ProductId) -> Unit) {
    val id = besides
    if (id == null) WaitingPane() else key(id) { product(id) }
}

// Their heads

@Composable
private fun Page.PhoneHead(modifier: Modifier) {
    PageHead(
        title = state.category.shelfTitle(),
        onBack = { onAction(Action.Open(Effect.Back)) },
        modifier = modifier
    ) { Stockroom() }
}

/**
 * The head of a phone's page that is low: the outer screen of a folding phone. The boards have no way to the filter
 * there; it stands beside the title, as it does in a wider window.
 */
@Composable
private fun Page.LowHead(modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = SquareSize),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackSquare({ onAction(Action.Open(Effect.Back)) })
        Title(type.title, Modifier.weight(1f))
        FilterLink()
        if (edges.hasStockroom) Stockroom()
    }
}

@Composable
private fun Page.Title(style: TextStyle, modifier: Modifier = Modifier) {
    PantrixText(
        state.category.shelfTitle(),
        modifier,
        style = style,
        maxLines = 1,
        role = TextRole.Heading(level = 1)
    )
}

@Composable
private fun Page.Stockroom() = StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })

@Composable
private fun Page.FilterLink() {
    LinkButton(
        catalogWords.current.filter,
        { onAction(Action.OpenFilter) },
        tagKey = "filter",
        isQuiet = true
    )
}

// The products

/**
 * The products under what stands over them, or why there are none.
 *
 * @param columns How many stand in a row.
 * @param height How high each one's bay is.
 * @param top The room over them. It is theirs, for the mark round a chosen product to have it.
 * @param isInside Whether the room at the sides is there already, but for that of the mark round a product.
 */
@Composable
private fun Page.Goods(
    columns: Int,
    height: Dp,
    top: Dp,
    isInside: Boolean = false,
    reachesBottom: Boolean = true,
    reachesEnd: Boolean = true
) {
    val room = insideBars(
        start = if (isInside) RingRoom else margin,
        end = if (isInside) RingRoom else edges.end,
        top = top,
        bottom = PantrixTheme.spacing.xl,
        reachesTop = false,
        reachesBottom = reachesBottom,
        reachesStart = !isInside,
        reachesEnd = reachesEnd && !isInside
    )
    when {
        state.products is LoadState.Failed ->
            Alone(room) { NotFetched(state.category) { onAction(Action.Refresh) } }

        state.shown?.isEmpty() == true -> Alone(room) { NoneFits(onAction) }

        // Another order, and another filter, begin at the top.
        else -> key(state.order, state.filter) { Grid(columns, height, room) }
    }
}

@Composable
private fun Page.Grid(columns: Int, height: Dp, room: PaddingValues) {
    val shown = state.shown
    PullToRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = { onAction(Action.Refresh) },
        modifier = Modifier.fillMaxSize()
    ) {
        ProductGrid(
            products = shown,
            columns = columns,
            height = height,
            onOpen = { onAction(Action.Open(Effect.Product(it))) },
            modifier = Modifier.fillMaxSize(),
            contentPadding = room,
            chosen = besides,
            over = state.older?.let { why -> { OlderShelfNotice(why) } },
            under = if (shown != null && state.filter.isEmpty) {
                { EndOfShelf(state.category, shown.size) }
            } else {
                null
            }
        ) { product ->
            QuickAdd(product, state.added?.takeIf { it.id == product.id }) { onAction(Action.Add(product)) }
        }
    }
}

@Composable
private fun Alone(room: PaddingValues, message: @Composable () -> Unit) =
    FillingPage(least = 380.dp, spacing = 0.dp, contentPadding = room, content = message)

/** How far the mark round a product reaches, and a little more. */
private val RingRoom = 8.dp

/** A narrow window lower than this has less said on it. */
private val LowBelow = 700.dp
