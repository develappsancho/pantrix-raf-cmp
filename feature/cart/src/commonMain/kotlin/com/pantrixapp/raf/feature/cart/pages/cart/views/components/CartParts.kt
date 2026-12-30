package com.pantrixapp.raf.feature.cart.pages.cart.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.NamedValue
import com.pantrixapp.raf.core.designsystem.parts.PageEdges
import com.pantrixapp.raf.core.designsystem.parts.QuantityStepper
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.StepperSize
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.WarningCard
import com.pantrixapp.raf.core.designsystem.parts.digits
import com.pantrixapp.raf.core.designsystem.parts.hasColumn
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.laidOutAt
import com.pantrixapp.raf.core.designsystem.parts.narrowFoot
import com.pantrixapp.raf.core.designsystem.parts.shippingText
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.shelf.StandingBay
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.feature.cart.cartWords
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Row
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Shortage
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.State
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.testing.TestScope
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec

/** The products in the cart, or bars in their place while they are on their way. */
@Composable
internal fun CartRows(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    val rows = state.rows
    if (rows.isEmpty()) {
        val waiting = cartWords.current.loading
        ListCard(modifier.clearAndSetSemantics { contentDescription = waiting }) {
            repeat(state.cart?.lines?.size ?: LIKELY) { place ->
                if (place > 0) PantrixHorizontalDivider()
                WaitingRow()
            }
        }
    } else {
        ListCard(modifier) {
            rows.forEachIndexed { place, row ->
                if (place > 0) PantrixHorizontalDivider()
                TestScope("line_${row.line.id.number}") {
                    CartRow(row, isShort = state.shortages.any { it.id == row.line.id }, onAction)
                }
            }
        }
    }
}

@Composable
private fun WaitingRow() {
    Row(
        Modifier.padding(PantrixTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WaitingBar(Modifier.size(BaySize), PantrixTheme.shapes.md)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)) {
            WaitingBar(Modifier.fillMaxWidth().padding(end = 80.dp).height(14.dp))
            WaitingBar(Modifier.size(96.dp, 36.dp), PantrixTheme.shapes.sm)
        }
    }
}

/** One product, how many of it, and what they cost together. */
@Composable
private fun CartRow(row: Row, isShort: Boolean, onAction: (Action) -> Unit) {
    val (line, product) = row
    Row(
        Modifier.padding(PantrixTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StandingBay(
            product.photo,
            product.tone,
            StandingSize.Height(0.95f),
            Modifier.size(BaySize),
            top = 2.dp,
            isSmall = true,
            shape = PantrixTheme.shapes.md
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                PantrixText(product.name, Modifier.weight(1f), style = type.strongBody, maxLines = 1)
                PantrixText(line.total.text(), style = type.price)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantityStepper(
                    quantity = line.quantity,
                    most = product.stock,
                    onFewer = { onAction(Action.SetQuantity(line.id, line.quantity - 1)) },
                    onMore = { onAction(Action.SetQuantity(line.id, line.quantity + 1)) },
                    size = StepperSize.Small,
                    isMarked = isShort
                )
                PantrixIconButton(
                    imageVector = RafIcons.Trash,
                    contentDescription = cartWords.current.remove(product.name),
                    onClick = { onAction(Action.Remove(line.id)) },
                    modifier = Modifier.laidOutAt(36.dp),
                    colors = ButtonColors(
                        container = Color.Transparent,
                        content = PantrixTheme.colors.textSecondary
                    ),
                    style = RemoveStyle,
                    tagKey = "remove"
                )
            }
        }
    }
}

private val RemoveStyle =
    IconButtonStyle(medium = IconButtonSizeStyle(size = 36.dp, iconSize = IconSizeSpec.Fixed(20.dp)))

/** Says that the shop has fewer of a product than the cart had. */
@Composable
internal fun ShortageCard(shortage: Shortage, modifier: Modifier = Modifier) {
    val left = PantrixTheme.strings.number(shortage.left)
    val wanted = PantrixTheme.strings.number(shortage.wanted)
    val isSoldOut = shortage.left == 0
    WarningCard(
        title = if (isSoldOut) {
            cartWords.current.soldOut(shortage.name)
        } else {
            cartWords.current.fewLeft(shortage.name, left)
        },
        words = if (isSoldOut) {
            cartWords.current.soldOutWords
        } else {
            cartWords.current.fewLeftWords(left, wanted)
        },
        icon = RafIcons.Box,
        tagKey = "shortage",
        modifier = modifier
    )
}

/** Where the order goes. */
@Composable
internal fun AddressRow(address: Address, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListCard(modifier) {
        PantrixListItem(
            headline = address.name,
            supportingText = PantrixTheme.strings.digits(address.line),
            leading = { IconSquare(RafIcons.Pin) },
            trailing = { RowArrow() },
            onClick = onClick,
            style = ListItemStyle(medium = ListItemSizeStyle(twoLineHeight = 64.dp)),
            headlineStyle = type.strongBody,
            supportingTextStyle = type.footnote,
            tagKey = "address"
        )
    }
}

/** What the products come to, and what bringing them costs. */
@Composable
internal fun Sums(bill: Bill, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(horizontal = PantrixTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        NamedValue(cartWords.current.subtotal, bill.subtotal.text())
        NamedValue(cartWords.current.shipping, bill.shippingText())
    }
}

/** What it all comes to, and the way on: a bar at the foot of a narrow page. */
@Composable
internal fun TotalBar(state: State, edges: PageEdges, onAction: (Action) -> Unit, widest: Dp) {
    // Beside the column of an iPhone Duo it is no bar: the column has its own ground.
    val isBar = !PantrixTheme.window.hasColumn
    val ground = if (isBar) PantrixTheme.colors.surface else Color.Transparent
    Column(Modifier.fillMaxWidth().background(ground)) {
        if (isBar) PantrixHorizontalDivider()
        Row(
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(insideBars(edges.margin, top = 14.dp, narrowFoot(14.dp), reachesTop = false, end = edges.end))
                .widthIn(max = widest),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.semantics(mergeDescendants = true) {}) {
                PantrixText(
                    cartWords.current.total,
                    style = type.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
                if (state.cart == null) {
                    WaitingBar(Modifier.padding(vertical = 3.dp).size(84.dp, 22.dp))
                } else {
                    PantrixText(state.bill.total.text(), style = type.title, maxLines = 1, tagKey = "total")
                }
            }
            Box(Modifier.weight(1f)) { CheckoutButton(state, onAction) }
        }
    }
}

@Composable
internal fun CheckoutButton(state: State, onAction: (Action) -> Unit) {
    MainButton(
        cartWords.current.toCheckout,
        { onAction(Action.Open(Effect.Checkout)) },
        tagKey = "checkout",
        enabled = state.rows.isNotEmpty(),
        style = ButtonStyle(medium = ButtonSizeStyle(horizontalPadding = 12.dp))
    )
}

private val BaySize = 84.dp

/** How many rows a cart is likely to have, until it is read. */
private const val LIKELY = 3
