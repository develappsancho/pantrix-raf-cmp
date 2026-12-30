package com.pantrixapp.raf.feature.cart.pages.cart.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.LoadState
import com.pantrixapp.raf.core.designsystem.parts.BillCard
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.cart.cartWords
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Removed
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.State
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.AddressRow
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.CartRows
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.CheckoutButton
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.CustomerQuestion
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.CustomerSheet
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.ShortageCard
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.Sums
import com.pantrixapp.raf.feature.cart.pages.cart.views.components.TotalBar
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.components.container.twopane.PantrixTwoPane
import com.pantrixui.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.components.overlay.snackbar.SnackbarDuration
import com.pantrixui.components.overlay.snackbar.SnackbarResult
import com.pantrixui.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun CartScreen(state: State, onAction: (Action) -> Unit, checkout: @Composable () -> Unit) {
    TestScope("cart") {
        val snackbars = rememberPantrixSnackbarState()
        OfferToPutBack(state.removed, snackbars, onAction)
        val page = Page(state, onAction, snackbars, pageEdges())
        when {
            state.cart?.isEmpty == true -> page.Alone { Empty(onAction) }

            state.products is LoadState.Failed -> page.Alone { NotFetched(onAction) }

            else -> when (CartArrangement.of(PantrixTheme.window)) {
                CartArrangement.Narrow -> page.Narrow()
                CartArrangement.BesideCheckout -> page.BesideCheckout { CheckoutOrQuestion(state, onAction, checkout) }
                CartArrangement.BesideBill -> page.BesideBill()
                CartArrangement.Tabletop -> page.Tabletop()
            }
        }
        // Beside the cart the question stands in the checkout's place.
        val isBeside = CartArrangement.of(PantrixTheme.window).showsCheckout
        CustomerSheet(visible = state.asksForCustomer && !isBeside, onAction)
    }
}

/** What each part of the page is drawn from. */
private class Page(
    val state: State,
    val onAction: (Action) -> Unit,
    val snackbars: PantrixSnackbarState,
    val edges: PageEdges
)

/** The checkout beside the cart, or for a guest the question who the order is for. */
@Composable
private fun CheckoutOrQuestion(state: State, onAction: (Action) -> Unit, checkout: @Composable () -> Unit) {
    when (state.isGuest) {
        true -> Box(
            Modifier
                .fillMaxSize()
                .wrapContentHeight()
                .verticalScroll(rememberScrollState())
                .padding(insideBars(horizontal = PantrixTheme.spacing.xl, reachesStart = false)),
            contentAlignment = Alignment.Center
        ) { CustomerQuestion(onAction, Modifier.widthIn(max = 360.dp)) }

        false -> checkout()

        null -> Unit
    }
}

/** Says what was taken out, and puts it back where the person asks for it. */
@Composable
private fun OfferToPutBack(removed: Removed?, snackbars: PantrixSnackbarState, onAction: (Action) -> Unit) {
    val words = cartWords.current.removed(removed?.name.orEmpty())
    val undo = cartWords.current.undo
    val tell by rememberUpdatedState(onAction)
    LaunchedEffect(removed) {
        if (removed == null) return@LaunchedEffect
        val answer = snackbars.show(
            message = words,
            actionLabel = undo,
            duration = SnackbarDuration.Long,
            closeButton = false,
            tagKey = "removed"
        )
        tell(if (answer == SnackbarResult.ActionPerformed) Action.PutBack else Action.ForgetRemoved)
    }
}

// The arrangements

@Composable
private fun Page.Narrow() {
    Column(Modifier.fillMaxSize()) {
        Goods(Modifier.weight(1f), showsSums = true, reachesBottom = false)
        TotalBar(state, edges, onAction, Widest)
    }
}

@Composable
private fun Page.BesideCheckout(checkout: @Composable () -> Unit) {
    if (PantrixTheme.window.posture.isBook) {
        PantrixTwoPane(
            first = { Goods(showsAddress = false, reachesEnd = false) },
            second = checkout,
            modifier = Modifier.fillMaxSize(),
            gap = 0.dp
        )
    } else {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val beside = minOf(420.dp, maxWidth / 2)
            Row {
                Goods(Modifier.weight(1f), showsAddress = false, reachesEnd = false)
                PantrixVerticalDivider(Modifier.fillMaxHeight())
                Box(Modifier.width(beside).fillMaxHeight()) { checkout() }
            }
        }
    }
}

@Composable
private fun Page.BesideBill() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Row(Modifier.widthIn(max = 1040.dp + edges.margin * 2)) {
            Goods(Modifier.weight(1f), widest = Dp.Infinity, reachesEnd = false)
            Box(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(insideBars(top = edges.top, bottom = edges.top, reachesStart = false))
                    .padding(end = edges.margin)
                    .width(if (edges.isShort) 300.dp else 360.dp)
            ) {
                BillCard(state.bill) { CheckoutButton(state, onAction) }
            }
        }
    }
}

@Composable
private fun Page.Tabletop() {
    PantrixTabletopLayout(
        content = { Goods(reachesBottom = false) },
        controls = {
            Box(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(insideBars(edges.margin, edges.top, edges.top, reachesTop = false)),
                contentAlignment = Alignment.TopCenter
            ) {
                BillCard(state.bill, Modifier.widthIn(max = 480.dp)) { CheckoutButton(state, onAction) }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

/** A page with nothing in the cart, or nothing to say of it: its title and a message. */
@Composable
private fun Page.Alone(message: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(insideBars(edges.margin, edges.top, end = edges.end))) {
            Title()
            state.shortages.forEach { ShortageCard(it, Modifier.padding(top = PantrixTheme.spacing.md)) }
            FillingPage(least = 380.dp, spacing = 0.dp, content = message)
        }
        Snackbars(isOverBar = false)
    }
}

@Composable
private fun Empty(onAction: (Action) -> Unit) {
    EmptyShelfMessage(
        title = cartWords.current.empty,
        words = cartWords.current.emptyWords,
        icon = RafIcons.Bag,
        button = cartWords.current.toShelf,
        onClick = { onAction(Action.Open(Effect.Shop)) },
        tagKey = "shop"
    )
}

@Composable
private fun NotFetched(onAction: (Action) -> Unit) {
    EmptyShelfMessage(
        title = cartWords.current.failed,
        words = cartWords.current.failedWords,
        icon = RafIcons.Close,
        button = cartWords.current.retry,
        onClick = { onAction(Action.Retry) },
        tagKey = "retry"
    )
}

// Its parts

@Composable
private fun Page.Title(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = SquareSize), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(
            cartWords.current.cart,
            Modifier.weight(1f),
            style = type.headline,
            role = TextRole.Heading(level = 1)
        )
        if (edges.hasStockroom) StockroomButton({ onAction(Action.Open(Effect.Stockroom)) })
    }
}

/**
 * The products and where they go, under the title.
 *
 * @param showsSums Whether what they come to stands under them.
 * @param showsAddress Whether where they go does. The checkout beside them asks for it.
 * @param widest Rows wider than this are hard to read from one end to the other.
 */
@Composable
private fun Page.Goods(
    modifier: Modifier = Modifier,
    showsSums: Boolean = false,
    showsAddress: Boolean = true,
    widest: Dp = Widest,
    reachesBottom: Boolean = true,
    reachesEnd: Boolean = true
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Title(
            Modifier
                .padding(
                    insideBars(edges.margin, edges.top, reachesBottom = false, reachesEnd = reachesEnd, end = edges.end)
                )
                .padding(bottom = PantrixTheme.spacing.xs)
                .widthIn(max = widest)
        )
        Box(Modifier.fillMaxWidth().weight(1f)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        insideBars(
                            edges.margin,
                            top = PantrixTheme.spacing.lg,
                            bottom = PantrixTheme.spacing.lg,
                            reachesTop = false,
                            reachesBottom = reachesBottom,
                            reachesEnd = reachesEnd,
                            end = edges.end
                        )
                    ),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val part = Modifier.widthIn(max = widest)
                state.shortages.forEach { ShortageCard(it, part) }
                CartRows(state, onAction, part)
                if (state.address != null && showsAddress) {
                    AddressRow(state.address, onClick = { onAction(Action.Checkout) }, part)
                }
                if (showsSums && state.cart != null) Sums(state.bill, part)
            }
            // Over the products, and never over the button that pays for them.
            Snackbars(isOverBar = !reachesBottom)
        }
    }
}

/**
 * What was just done. Pantrix UI finding 4: in the drawing an icon stands before its words, and its button on a ground
 * of its own.
 *
 * @param isOverBar Whether something of the page's own stands under it, and the system's bar under that.
 */
@Composable
private fun Page.Snackbars(isOverBar: Boolean) {
    val taken = if (isOverBar) Modifier.consumeWindowInsets(WindowInsets.safeDrawing) else Modifier
    Box(taken.fillMaxSize()) { PantrixSnackbarHost(snackbars) }
}

private val Widest = 640.dp
