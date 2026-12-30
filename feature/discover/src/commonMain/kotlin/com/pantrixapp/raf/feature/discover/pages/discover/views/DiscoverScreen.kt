package com.pantrixapp.raf.feature.discover.pages.discover.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.CategoryTile
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.OlderShelfNotice
import com.pantrixapp.raf.core.designsystem.parts.PullToRefresh
import com.pantrixapp.raf.core.designsystem.parts.RafLogo
import com.pantrixapp.raf.core.designsystem.parts.SearchButton
import com.pantrixapp.raf.core.designsystem.parts.SquareButton
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.laidOutAtHeight
import com.pantrixapp.raf.core.designsystem.parts.narrowEnd
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.roomBesideFold
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.discover.discoverWords
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Action
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Effect
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.Notice
import com.pantrixapp.raf.feature.discover.pages.discover.DiscoverContract.State
import com.pantrixapp.raf.feature.discover.pages.discover.views.components.CrashNotice
import com.pantrixapp.raf.feature.discover.pages.discover.views.components.WeeklyShelfLayout
import com.pantrixapp.raf.feature.discover.pages.discover.views.components.WeeklyShelfView
import com.pantrixui.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole
import com.pantrixui.foundation.token.typography.TypeRole

/** What the page draws of a state. */
@Composable
internal fun DiscoverScreen(state: State, onAction: (Action) -> Unit) {
    TestScope("discover") {
        PullToRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(Action.Refresh) },
            modifier = Modifier.fillMaxSize(),
            top = LocalPantrixScaffoldPadding.current.calculateTopPadding()
        ) {
            when (val arrangement = DiscoverArrangement.of(PantrixTheme.window)) {
                is DiscoverArrangement.Narrow -> NarrowPage(state, arrangement.isLow, onAction)
                DiscoverArrangement.Short -> ShortPage(state, onAction)
                DiscoverArrangement.Upright -> UprightPage(state, onAction)
                is DiscoverArrangement.Spread -> SpreadPage(state, arrangement.layout, onAction)
                DiscoverArrangement.Book -> BookPage(state, onAction)
                DiscoverArrangement.Tabletop -> TabletopPage(state, onAction)
            }
        }
    }
}

// The arrangements

@Composable
private fun NarrowPage(state: State, isLow: Boolean, onAction: (Action) -> Unit) {
    val hasColumn = PantrixTheme.window.hasColumn
    Page(
        least = 360.dp,
        spacing = if (isLow) PantrixTheme.spacing.lg else PantrixTheme.spacing.xl,
        isNarrow = true
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = SquareSize),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RafLogo()
            Spacer(Modifier.weight(1f))
            SignIn(state, onAction)
            if (!hasColumn) StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })
        }
        NoticeOrSearch(state, height = if (isLow) 48.dp else 52.dp, onAction)
        ShelfOrMessage(state, WeeklyShelfLayout.Compact, onAction) {
            TitleRow(type.title) { SeeAll(state, onAction) }
        }
    }
}

@Composable
private fun ShortPage(state: State, onAction: (Action) -> Unit) {
    Page(least = 220.dp, spacing = 14.dp, vertical = PageGap) {
        TitleRow(type.title) {
            SignIn(state, onAction)
            SquareButton(
                RafIcons.Search,
                discoverWords.current.search,
                { onAction(Action.Open(Effect.Search)) },
                tagKey = "search"
            )
            StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })
        }
        if (state.notice != null) NoticeAlone(state, onAction)
        ShelfOrMessage(state, WeeklyShelfLayout.Row, onAction)
    }
}

@Composable
private fun UprightPage(state: State, onAction: (Action) -> Unit) {
    Page(least = 560.dp, spacing = PageGap) {
        TitleRow(type.headline, Modifier.heightIn(min = SquareSize)) {
            SignIn(state, onAction)
            SeeAll(state, onAction)
        }
        NoticeOrSearch(state, height = 48.dp, onAction)
        ShelfOrMessage(state, WeeklyShelfLayout.Tall, onAction)
    }
}

@Composable
private fun SpreadPage(state: State, layout: WeeklyShelfLayout, onAction: (Action) -> Unit) {
    val isWidest = layout == WeeklyShelfLayout.Widest
    val gap = if (isWidest) PantrixTheme.spacing.xxl else PageGap
    Page(least = 380.dp, spacing = gap, vertical = if (isWidest) WidestEdge else WideMargin) {
        TitleRow(if (isWidest) type.display else type.headline) {
            SignIn(state, onAction)
            Search(48.dp, onAction, Modifier.widthIn(max = if (isWidest) 340.dp else 300.dp))
        }
        if (state.notice != null) NoticeAlone(state, onAction)
        ShelfOrMessage(state, layout, onAction)
    }
}

@Composable
private fun BookPage(state: State, onAction: (Action) -> Unit) {
    PantrixTwoPane(
        first = {
            Page(least = 380.dp, spacing = PageGap, end = roomBesideFold(), reachesEnd = false) {
                // As high as the search field beside it, so that the two shelves stand on one line.
                TitleRow(type.headline, Modifier.heightIn(min = 48.dp)) { SignIn(state, onAction) }
                ShelfOrMessage(state, WeeklyShelfLayout.BookStart, onAction)
            }
        },
        second = {
            Page(least = 380.dp, spacing = PageGap, start = roomBesideFold(), reachesStart = false) {
                NoticeOrSearch(state, height = 48.dp, onAction)
                // What failed is said once, in the first half.
                if (state.shelf is LoadState.Failed) {
                    Box(Modifier)
                } else {
                    ShelfOrMessage(state, WeeklyShelfLayout.BookEnd, onAction)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun TabletopPage(state: State, onAction: (Action) -> Unit) {
    val bars = LocalPantrixScaffoldPadding.current
    PantrixTabletopLayout(
        content = {
            // The bar lies under the other half.
            Page(least = 200.dp, spacing = 0.dp, vertical = PantrixTheme.spacing.xl, reachesBottom = false) {
                ShelfOrMessage(state, WeeklyShelfLayout.Row, onAction)
            }
        },
        controls = {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = bars.calculateBottomPadding())
                    .padding(PantrixTheme.spacing.xxl),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
            ) {
                TitleRow(type.headline) {
                    SignIn(state, onAction)
                    Search(48.dp, onAction, Modifier.widthIn(max = 340.dp))
                }
                if (state.notice != null) NoticeAlone(state, onAction)
                Categories(state, onAction)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * A column as high as its room, whose shelf takes what is left. In less room it scrolls.
 *
 * @param isNarrow Whether the window is as narrow as a phone. A half of a wider one is as narrow, and keeps the wide
 *   one's margins.
 * @param vertical The page's own room over and under it, where it is not a narrow one.
 * @param reachesBottom Whether it reaches the window's foot, and what lies there.
 * @param reachesStart Whether it reaches the window's start, and not a fold there. So does [reachesEnd] say of the end.
 * @param start Its room at its start, or null for that of every page. So is [end].
 */
@Composable
private fun Page(
    least: Dp,
    spacing: Dp,
    isNarrow: Boolean = false,
    vertical: Dp = WideMargin,
    reachesBottom: Boolean = true,
    reachesStart: Boolean = true,
    reachesEnd: Boolean = true,
    start: Dp? = null,
    end: Dp? = null,
    content: @Composable () -> Unit
) {
    val margin = if (isNarrow) PantrixTheme.layout.margin else maxOf(PantrixTheme.layout.margin, WideMargin)
    val hasColumn = PantrixTheme.window.hasColumn
    FillingPage(
        least = least,
        spacing = spacing,
        contentPadding = insideBars(
            horizontal = margin,
            top = when {
                hasColumn -> PantrixTheme.spacing.xl
                isNarrow -> PantrixTheme.spacing.xs
                else -> vertical
            },
            bottom = when {
                hasColumn -> PantrixTheme.spacing.xs
                isNarrow -> PantrixTheme.spacing.xl
                else -> vertical
            },
            reachesBottom = reachesBottom,
            reachesStart = reachesStart,
            reachesEnd = reachesEnd,
            start = start ?: margin,
            end = end ?: if (isNarrow) narrowEnd() else margin
        ),
        content = content
    )
}

// Their parts

/** The shelf with what stands over it, or why there is none. */
@Composable
private fun ShelfOrMessage(
    state: State,
    layout: WeeklyShelfLayout,
    onAction: (Action) -> Unit,
    title: (@Composable () -> Unit)? = null
) {
    if (state.shelf is LoadState.Failed) {
        EmptyShelfMessage(
            title = discoverWords.current.failed,
            words = discoverWords.current.failedWords,
            icon = RafIcons.Close,
            button = discoverWords.current.retry,
            onClick = { onAction(Action.Refresh) },
            tagKey = "retry"
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            title?.invoke()
            WeeklyShelfView(
                layout,
                state.shelf.valueOrNull?.value?.products,
                onOpen = { onAction(Action.Open(Effect.Product(it))) },
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TitleRow(style: TextStyle, modifier: Modifier = Modifier, end: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // It is measured first: what stands beside the title gives way.
        PantrixText(discoverWords.current.title, style = style, role = TextRole.Heading(level = 1))
        Row(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            content = end
        )
    }
}

@Composable
private fun SeeAll(state: State, onAction: (Action) -> Unit) {
    when (state.shelf) {
        LoadState.Loading -> WaitingBar(Modifier.size(56.dp, 16.dp))

        is LoadState.Failed -> Unit

        is LoadState.Loaded -> PantrixButton(
            text = discoverWords.current.all,
            onClick = { onAction(Action.Open(Effect.Catalog(null))) },
            modifier = Modifier.laidOutAtHeight(28.dp),
            variant = ButtonVariant.Text,
            size = ButtonSize.Small,
            trailingIcon = { PantrixIcon(RafIcons.Forward, contentDescription = null, size = 16.dp) },
            style = SeeAllStyle,
            tagKey = "all"
        )
    }
}

@Composable
private fun SignIn(state: State, onAction: (Action) -> Unit) {
    if (!state.isGuest) return
    PantrixButton(
        text = discoverWords.current.signIn,
        onClick = { onAction(Action.Open(Effect.SignIn)) },
        modifier = Modifier.laidOutAtHeight(SquareSize),
        variant = ButtonVariant.Outline,
        style = SignInStyle,
        colors = quietButtonColors(),
        tagKey = "sign_in"
    )
}

@Composable
private fun Search(height: Dp, onAction: (Action) -> Unit, modifier: Modifier = Modifier) =
    SearchButton(height, { onAction(Action.Open(Effect.Search)) }, modifier)

@Composable
private fun NoticeOrSearch(state: State, height: Dp, onAction: (Action) -> Unit) {
    if (state.notice == null) Search(height, onAction) else NoticeAlone(state, onAction)
}

@Composable
private fun NoticeAlone(state: State, onAction: (Action) -> Unit) {
    when (val notice = state.notice) {
        is Notice.Older -> OlderShelfNotice(notice.why)
        Notice.Crashed -> CrashNotice({ onAction(Action.CloseNotice) })
        null -> Unit
    }
}

@Composable
private fun Categories(state: State, onAction: (Action) -> Unit) {
    val week = state.shelf.valueOrNull?.value
    Row(Modifier.height(116.dp), horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
        ProductCategory.entries.forEach { category ->
            if (week == null) return@forEach
            CategoryTile(
                category = category,
                count = week.counts[category] ?: 0,
                product = week.products.firstOrNull { it.id == category.face },
                onClick = { onAction(Action.Open(Effect.Catalog(category))) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private val PageGap = 18.dp
private val WideMargin = 24.dp
private val WidestEdge = 32.dp

private val SeeAllStyle = ButtonStyle(
    small = ButtonSizeStyle(
        height = 28.dp,
        horizontalPadding = 0.dp,
        iconSize = IconSizeSpec.Fixed(16.dp),
        labelRole = TypeRole.Footnote,
        labelWeight = FontWeight.SemiBold
    )
)

private val SignInStyle = ButtonStyle(
    shape = ShapeRole.Small,
    medium = ButtonSizeStyle(height = SquareSize, horizontalPadding = 14.dp, labelRole = TypeRole.Label)
)
