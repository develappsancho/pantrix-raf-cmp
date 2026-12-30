package com.pantrixapp.raf.feature.checkout.pages.checkout.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Step
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What can be done on the step that is open. While the bank is asked there is nothing.
 *
 * @param isInOneRow Whether two buttons stand beside one another, where a page is low.
 */
@Composable
internal fun CheckoutFoot(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    isInOneRow: Boolean = false
) {
    TwoButtons(isInOneRow, modifier) { room ->
        when (state.step) {
            Step.Address -> MainButton(
                checkoutWords.current.toCard,
                { onAction(Action.ToCard) },
                tagKey = "to_card",
                room,
                enabled = state.book.chosen != null && !state.cart.isEmpty
            )

            Step.NewAddress -> MainButton(
                checkoutWords.current.keepAddress,
                { onAction(Action.KeepAddress) },
                tagKey = "keep_address",
                room
            )

            Step.Card -> MainButton(
                checkoutWords.current.pay(state.bill.total.text()),
                { onAction(Action.Pay) },
                tagKey = "pay",
                room,
                enabled = !state.cart.isEmpty && (state.savedCard != null || state.toldCardFaults.isEmpty())
            )

            Step.Paying -> Unit

            Step.Declined -> {
                MainButton(
                    checkoutWords.current.retry,
                    { onAction(Action.Pay) },
                    tagKey = "pay",
                    room,
                    enabled = state.toldCardFaults.isEmpty()
                )
                QuietButton(checkoutWords.current.toCart, "to_cart", room) { onAction(Action.Leave) }
            }

            Step.Unanswered -> {
                MainButton(
                    checkoutWords.current.toOrders,
                    { onAction(Action.ToOrders) },
                    tagKey = "to_orders",
                    room
                )
                QuietButton(checkoutWords.current.retry, "pay", room) { onAction(Action.Pay) }
            }
        }
    }
}

/** The main button and the quiet one, under one another or side by side. */
@Composable
internal fun TwoButtons(isInOneRow: Boolean, modifier: Modifier, buttons: @Composable (Modifier) -> Unit) {
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
    if (isInOneRow) {
        Row(modifier.fillMaxWidth(), horizontalArrangement = gap) { buttons(Modifier.weight(1f)) }
    } else {
        Column(modifier.fillMaxWidth(), verticalArrangement = gap) { buttons(Modifier) }
    }
}

/** A button that stands beside the page's main one. */
@Composable
internal fun QuietButton(
    text: String,
    tagKey: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    PantrixButton(
        text,
        onClick,
        modifier,
        variant = ButtonVariant.Outline,
        fullWidth = true,
        leadingIcon = leadingIcon,
        colors = quietButtonColors(),
        tagKey = tagKey
    )
}
