package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.pantrixapp.raf.core.designsystem.parts.Answer
import com.pantrixapp.raf.core.designsystem.parts.BackSquare
import com.pantrixapp.raf.core.designsystem.parts.BillCard
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.FillingPage
import com.pantrixapp.raf.core.designsystem.parts.PageHead
import com.pantrixapp.raf.core.designsystem.parts.RafQuestion
import com.pantrixapp.raf.core.designsystem.parts.SquareSize
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.overKeyboard
import com.pantrixapp.raf.core.designsystem.parts.pageEdges
import com.pantrixapp.raf.core.designsystem.shelf.BoughtShelf
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Step
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.AddressStep
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.CardStep
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.CheckoutFoot
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.DeclinedStep
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.NewAddressStep
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.NotMeasuredLine
import com.pantrixapp.raf.feature.checkout.pages.checkout.views.components.PayingStep
import com.pantrixapp.raf.feature.checkout.pages.views.CheckoutStep
import com.pantrixapp.raf.feature.checkout.pages.views.StepBar
import com.pantrixui.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.foundation.adaptive.WindowWidthClass
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme

/** What the page draws of a state. */
@Composable
internal fun CheckoutScreen(state: State, onAction: (Action) -> Unit, isBesideCart: Boolean = false) {
    TestScope("checkout") {
        // The platform's way back would leave without asking what is to become of the card, and past the step before.
        OnWayBack(isHeard = state.hasWayBack) { onAction(Action.Back) }
        when (val room = CheckoutRoom.of(PantrixTheme.window, isBesideCart)) {
            CheckoutRoom.Page, CheckoutRoom.Tight -> OnePage(state, room, onAction)
            CheckoutRoom.Pane -> PaneBesideCart(state, onAction)
            CheckoutRoom.Wide -> WidePage(state, onAction)
            CheckoutRoom.Tabletop -> TabletopPage(state, onAction)
        }
        RafQuestion(
            visible = state.asksToLeave,
            onDismiss = { onAction(Action.Stay) },
            title = checkoutWords.current.leaveTitle,
            message = checkoutWords.current.leaveWords,
            icon = RafIcons.Card,
            tagKey = "leave",
            first = Answer(checkoutWords.current.stay, tagKey = "stay") { onAction(Action.Stay) },
            second = Answer(checkoutWords.current.leave, tagKey = "leave") { onAction(Action.Leave) }
        )
    }
}

/** Hears Android's way back, the swipe of iOS and Escape. A preview has none of them, and no one to tell of them. */
@Composable
private fun OnWayBack(isHeard: Boolean, onBack: () -> Unit) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val way = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(way, isBackEnabled = isHeard, onBackCompleted = onBack)
}

// The arrangements

@Composable
private fun OnePage(state: State, room: CheckoutRoom, onAction: (Action) -> Unit) {
    val isTight = room == CheckoutRoom.Tight
    val edges = pageEdges()
    val top = if (PantrixTheme.window.run { isNarrow && !hasColumn }) 0.dp else edges.top
    val bottom = narrowFoot(PantrixTheme.spacing.md)
    Column(
        Modifier
            .fillMaxSize()
            .padding(insideBars(edges.margin, top, bottom, end = edges.end))
            .overKeyboard(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val part = Modifier.widthIn(max = 560.dp)
        PageHead(
            title = checkoutWords.current.checkout,
            // The bank has been asked: there is no way back from that.
            onBack = if (state.step == Step.Paying) null else ({ onAction(Action.Back) }),
            modifier = part,
            isLeading = isTight
        )
        Steps(state, onAction, part.padding(top = PantrixTheme.spacing.md))
        OpenStep(state, room, onAction, part.weight(1f))
        CheckoutFoot(state, onAction, part.padding(top = PantrixTheme.spacing.md))
    }
}

@Composable
private fun PaneBesideCart(state: State, onAction: (Action) -> Unit) {
    // The window may be the pane alone here, and a pane keeps the distance of a wide page.
    val margin = PantrixTheme.spacing.xxl
    Column(Modifier.fillMaxSize().padding(insideBars(margin, margin, margin, reachesStart = false)).overKeyboard()) {
        Steps(state, onAction)
        OpenStep(state, CheckoutRoom.Pane, onAction, Modifier.weight(1f))
        CheckoutFoot(state, onAction, Modifier.padding(top = PantrixTheme.spacing.md))
    }
}

@Composable
private fun WidePage(state: State, onAction: (Action) -> Unit) {
    val isShort = PantrixTheme.window.isShort
    val margin = PantrixTheme.layout.margin
    val edge = if (isShort) 18.dp else margin
    Box(
        Modifier.fillMaxSize().padding(insideBars(margin, edge)).overKeyboard(),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            Modifier.widthIn(max = 1040.dp).fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(if (isShort) PantrixTheme.spacing.xxl else 36.dp)
        ) {
            Column(Modifier.weight(1f)) {
                BackAndSteps(state, onAction)
                OpenStep(state, CheckoutRoom.Wide, onAction, Modifier.weight(1f))
            }
            Column(
                Modifier
                    .width(if (isShort) 300.dp else 360.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = edge),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
            ) {
                if (!isShort && state.products.isNotEmpty()) {
                    BoughtShelf(state.products, Modifier.fillMaxWidth().height(172.dp))
                }
                BillCard(state.bill) { CheckoutFoot(state, onAction) }
            }
        }
    }
}

@Composable
private fun TabletopPage(state: State, onAction: (Action) -> Unit) {
    val margin = PantrixTheme.layout.margin
    val isWide = PantrixTheme.window.widthClass >= WindowWidthClass.Expanded
    PantrixTabletopLayout(
        content = {
            Row(
                Modifier.fillMaxSize().padding(insideBars(margin, margin, margin, reachesBottom = false)),
                horizontalArrangement = Arrangement.spacedBy(margin)
            ) {
                if (state.products.isNotEmpty()) {
                    BoughtShelf(state.products, Modifier.weight(1f).fillMaxHeight(), isNamed = true)
                }
                BillCard(state.bill, Modifier.width(if (isWide) 320.dp else 260.dp).fillMaxHeight())
            }
        },
        controls = {
            Column(
                Modifier.fillMaxSize().padding(insideBars(margin, margin, margin, reachesTop = false)).overKeyboard()
            ) {
                BackAndSteps(state, onAction)
                OpenStep(state, CheckoutRoom.Tabletop, onAction, Modifier.weight(1f))
                Row(
                    Modifier.padding(top = PantrixTheme.spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isCard = state.step == Step.Card && state.savedCard == null
                    if (isCard) NotMeasuredLine(Modifier.weight(1f))
                    val room = if (isCard) Modifier.width(320.dp) else Modifier.weight(1f)
                    CheckoutFoot(state, onAction, room, isInOneRow = true)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

// Their parts

/**
 * The way back at the start of the steps, for a page that says by them alone what it is: in a wide window, and on a
 * table. The drawing has none there, and no other way out is seen but for the cart's own place pressed again.
 */
@Composable
private fun BackAndSteps(state: State, onAction: (Action) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The bank has been asked: there is no way back from that, and the steps stay where they are.
        if (state.step == Step.Paying) Box(Modifier.size(SquareSize)) else BackSquare({ onAction(Action.Back) })
        Steps(state, onAction, Modifier.weight(1f))
    }
}

@Composable
private fun Steps(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    val isAddress = state.step == Step.Address || state.step == Step.NewAddress
    StepBar(
        current = if (isAddress) CheckoutStep.Address else CheckoutStep.Card,
        modifier = modifier,
        isWrong = state.step == Step.Declined || state.step == Step.Unanswered,
        onFirst = if (state.step == Step.Card) ({ onAction(Action.Back) }) else null
    )
}

/** The step that is open. It scrolls where it is higher than its room, and each step begins at its top. */
@Composable
private fun OpenStep(state: State, room: CheckoutRoom, onAction: (Action) -> Unit, modifier: Modifier) {
    val edge = when (room) {
        // Half a window is low, and the square beside the steps leaves room under them already.
        CheckoutRoom.Tabletop -> PantrixTheme.spacing.md

        CheckoutRoom.Tight -> PantrixTheme.spacing.lg

        else -> PantrixTheme.spacing.xl
    }
    when (state.step) {
        Step.Paying -> FillingPage(least = 220.dp, spacing = 0.dp, modifier.fillMaxWidth()) {
            PayingStep(state.bill.total)
        }

        Step.Unanswered -> FillingPage(least = 340.dp, spacing = 0.dp, modifier.fillMaxWidth()) {
            EmptyShelfMessage(
                title = checkoutWords.current.unanswered,
                words = checkoutWords.current.unansweredWords,
                icon = RafIcons.Clock
            )
        }

        Step.Address, Step.NewAddress, Step.Card, Step.Declined -> key(state.step) {
            Box(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = edge)) {
                when (state.step) {
                    Step.Address -> AddressStep(state, onAction)
                    Step.NewAddress -> NewAddressStep(state, onAction)
                    Step.Declined -> DeclinedStep(state, onAction)
                    else -> CardStep(state, room, onAction)
                }
            }
        }
    }
}
