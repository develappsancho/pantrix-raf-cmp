package com.pantrixapp.raf.feature.product.pages.product.views

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.LightUnderStatusBar
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowEnd
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.roomBesideFold
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State
import com.pantrixapp.raf.feature.product.pages.product.views.components.AddedSheet
import com.pantrixapp.raf.feature.product.pages.product.views.components.HeroCorners
import com.pantrixapp.raf.feature.product.pages.product.views.components.ProductButtons
import com.pantrixapp.raf.feature.product.pages.product.views.components.ProductHero
import com.pantrixapp.raf.feature.product.pages.product.views.components.ProductPath
import com.pantrixapp.raf.feature.product.pages.product.views.components.ProductWords
import com.pantrixapp.raf.feature.product.pages.reviews.views.ReviewsList
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.container.scaffold.LocalPantrixScaffoldPadding
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PaneSize
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun ProductScreen(state: State, onAction: (Action) -> Unit, isBesideList: Boolean = false) {
    TestScope("product") {
        val product = state.product
        if (product is LoadState.Failed) {
            Missing(product.failure, onAction, isBesideList)
        } else {
            when (ProductArrangement.of(PantrixTheme.window, isBesideList)) {
                ProductArrangement.Narrow -> NarrowPage(state, onAction)
                ProductArrangement.Card -> CardPage(state, onAction)
                ProductArrangement.Beside -> BesidePage(state, onAction)
                ProductArrangement.Wide -> WidePage(state, onAction)
                ProductArrangement.Tabletop -> TabletopPage(state, onAction)
                ProductArrangement.Pane -> PaneBesideList(state, onAction)
            }
        }
        AddedSheet(state.added, onAction)
        ProductPhotoScreen(
            product = state.product.valueOrNull,
            visible = state.showsPhoto,
            onClose = { onAction(Action.ClosePhoto) }
        )
    }
}

// The arrangements

@Composable
private fun NarrowPage(state: State, onAction: (Action) -> Unit) {
    // The picture lies behind the status bar.
    val bar = LocalPantrixScaffoldPadding.current.calculateTopPadding()
    val top = bar + PantrixTheme.spacing.xs
    val height = top + 338.dp
    val scroll = rememberScrollState()
    val foot = with(LocalDensity.current) { (height - bar / 2).roundToPx() }
    val isUnderBar by remember(foot) { derivedStateOf { scroll.value < foot } }
    LightUnderStatusBar(isUnderBar && state.product.valueOrNull != null)
    ButtonsBelow(state, onAction, scroll) {
        Column(Modifier.padding(bottom = PantrixTheme.spacing.lg), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            ProductHero(
                state,
                HeroCorners.Below,
                share = 0.765f,
                onAction,
                Modifier.fillMaxWidth().height(height),
                buttonsTop = top,
                showsCart = true
            )
            ProductWords(state, onAction, Modifier.padding(horizontal = PantrixTheme.layout.margin))
        }
    }
}

@Composable
private fun CardPage(state: State, onAction: (Action) -> Unit) {
    val window = PantrixTheme.window
    val isSmall = window.isNarrow
    ButtonsBelow(state, onAction) {
        Column(
            Modifier.padding(
                insideBars(
                    horizontal = PantrixTheme.layout.margin,
                    top = when {
                        window.hasColumn -> PantrixTheme.spacing.xl
                        isSmall -> PantrixTheme.spacing.xs
                        else -> PantrixTheme.spacing.xxl
                    },
                    bottom = PantrixTheme.spacing.lg,
                    reachesBottom = false,
                    end = narrowEnd()
                )
            ),
            verticalArrangement = Arrangement.spacedBy(PartGap)
        ) {
            ProductHero(
                state,
                HeroCorners.All,
                share = if (isSmall) 0.92f else 0.765f,
                onAction,
                Modifier.fillMaxWidth().height(if (isSmall) 246.dp else maxOf(420.dp, window.size.height * 0.48f)),
                showsCart = isSmall && !window.hasColumn
            )
            ProductWords(state, onAction)
        }
    }
}

@Composable
private fun BesidePage(state: State, onAction: (Action) -> Unit) {
    val isBook = PantrixTheme.window.posture.isBook
    val margin = PantrixTheme.layout.margin
    val edge = if (PantrixTheme.window.isShort) PartGap else margin
    // Nothing stands on the fold.
    val fold = if (isBook) roomBesideFold() else 0.dp
    PantrixTwoPane(
        first = {
            ProductHero(state, HeroCorners.All, share = 0.88f, onAction, Modifier.fillMaxSize().padding(end = fold))
        },
        second = {
            Column(
                Modifier.fillMaxSize().padding(start = fold),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                Box(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
                    ProductWords(state, onAction)
                }
                ProductButtons(state, onAction)
            }
        },
        modifier = Modifier.fillMaxSize().padding(insideBars(horizontal = margin, top = edge, bottom = edge)),
        firstSize = PaneSize.Fraction(if (PantrixTheme.window.isShort) 0.437f else 0.47f),
        gap = PantrixTheme.spacing.xxl
    )
}

@Composable
private fun WidePage(state: State, onAction: (Action) -> Unit) {
    val margin = PantrixTheme.layout.margin
    Column(
        Modifier.fillMaxSize().padding(insideBars(horizontal = margin, top = 32.dp, bottom = 32.dp)),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xxl)
    ) {
        ProductPath(state, onAction)
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(margin)) {
            ProductHero(
                state,
                HeroCorners.All,
                share = 0.71f,
                onAction,
                Modifier.fillMaxHeight().weight(1f),
                showsBack = false
            )
            Column(
                Modifier.width(440.dp).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                ProductWords(state, onAction, showsDetails = false)
                ProductButtons(state, onAction)
                state.product.valueOrNull?.let { ReviewsList(it) }
            }
        }
    }
}

@Composable
private fun TabletopPage(state: State, onAction: (Action) -> Unit) {
    val isNarrow = PantrixTheme.window.widthClass < WindowWidthClass.Expanded
    val bars = LocalPantrixScaffoldPadding.current
    LightUnderStatusBar(state.product.valueOrNull != null)
    PantrixTabletopLayout(
        content = {
            ProductHero(
                state,
                HeroCorners.None,
                share = 0.88f,
                onAction,
                Modifier.fillMaxSize(),
                buttonsTop = bars.calculateTopPadding() + PantrixTheme.spacing.md
            )
        },
        controls = {
            val room = Modifier.fillMaxSize().padding(bottom = bars.calculateBottomPadding())
            if (isNarrow) {
                Column(
                    room.padding(PantrixTheme.spacing.xxl),
                    verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
                ) {
                    TabletopWords(state, onAction, Modifier.weight(1f))
                    TabletopButtons(state, onAction, Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    room.padding(horizontal = 32.dp, vertical = PantrixTheme.spacing.xxl),
                    horizontalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    TabletopWords(state, onAction, Modifier.weight(1f))
                    TabletopButtons(state, onAction, Modifier.width(340.dp))
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun TabletopWords(state: State, onAction: (Action) -> Unit, modifier: Modifier) {
    Box(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        ProductWords(state, onAction, showsDetails = false)
    }
}

@Composable
private fun TabletopButtons(state: State, onAction: (Action) -> Unit, modifier: Modifier) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProductButtons(state, onAction)
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(RafIcons.Truck, null, size = 18.dp, tint = PantrixTheme.colors.textSecondary)
            PantrixText(
                productWords.current.delivery,
                style = type.footnote,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

@Composable
private fun PaneBesideList(state: State, onAction: (Action) -> Unit) {
    // The window may be the pane alone here, and a pane keeps the distance of a wide page.
    val margin = PantrixTheme.spacing.xxl
    val window = PantrixTheme.window
    val picture = window.size.height * if (window.isNarrow) 0.44f else 0.42f
    Column(Modifier.fillMaxSize().padding(insideBars(margin, margin, margin, reachesStart = false))) {
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(PartGap)
        ) {
            // The list has the way back, and the bar beside it the way to the cart.
            ProductHero(
                state,
                HeroCorners.All,
                share = 0.88f,
                onAction,
                Modifier.fillMaxWidth().height(maxOf(240.dp, picture)),
                showsBack = false
            )
            ProductWords(state, onAction)
        }
        ProductButtons(state, onAction, Modifier.padding(top = PantrixTheme.spacing.md))
    }
}

/** What scrolls, over the buttons that stay. */
@Composable
private fun ButtonsBelow(
    state: State,
    onAction: (Action) -> Unit,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll)) { content() }
        ProductButtons(
            state,
            onAction,
            Modifier.padding(
                insideBars(
                    horizontal = PantrixTheme.layout.margin,
                    top = PantrixTheme.spacing.md,
                    bottom = narrowFoot(PantrixTheme.spacing.md),
                    reachesTop = false,
                    end = narrowEnd()
                )
            )
        )
    }
}

/** A page that has no product to show. */
@Composable
private fun Missing(why: ShopFailure, onAction: (Action) -> Unit, isBesideList: Boolean) {
    val margin = PantrixTheme.layout.margin
    Column(Modifier.fillMaxSize().padding(insideBars(horizontal = margin, reachesStart = !isBesideList))) {
        if (!isBesideList) {
            PageHead(productWords.current.product, onBack = { onAction(Action.Open(Effect.Back)) })
        }
        FillingPage(least = 400.dp, spacing = 0.dp) {
            if (why == ShopFailure.NotFound) {
                EmptyShelfMessage(
                    title = productWords.current.gone,
                    words = productWords.current.goneWords,
                    icon = RafIcons.Search,
                    button = productWords.current.toKitchen,
                    onClick = { onAction(Action.Open(Effect.Catalog)) },
                    tagKey = "to_shelf",
                    tones = BayTone.Sage to BayTone.Lilac
                )
            } else {
                NotFetched(onRetry = { onAction(Action.Retry) })
            }
        }
    }
}

/** Says that the server had no answer, and offers to ask again. */
@Composable
internal fun NotFetched(onRetry: () -> Unit) {
    EmptyShelfMessage(
        title = productWords.current.failed,
        words = productWords.current.failedWords,
        icon = RafIcons.Close,
        button = productWords.current.retry,
        onClick = onRetry,
        tagKey = "retry"
    )
}

private val PartGap = 18.dp
