package com.pantrixapp.raf.feature.cart.pages.cart.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.RafSheet
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.cart.cartWords
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Action
import com.pantrixapp.raf.feature.cart.pages.cart.CartContract.Effect
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/** Asks a guest who the order is for, over the cart. */
@Composable
internal fun CustomerSheet(visible: Boolean, onAction: (Action) -> Unit) {
    val onDismiss = { onAction(Action.CloseCustomerQuestion) }
    RafSheet(visible, onDismiss, cartWords.current.signInFirst, tagKey = "customer") {
        Column(
            Modifier.padding(horizontal = PantrixTheme.spacing.xl).padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Why()
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                ChooseButton(onAction)
                PantrixButton(
                    cartWords.current.stay,
                    onDismiss,
                    variant = ButtonVariant.Outline,
                    fullWidth = true,
                    colors = quietButtonColors(),
                    tagKey = "stay"
                )
            }
        }
    }
}

/** The same in a place of its own beside the cart, where there is nothing to go back to. */
@Composable
internal fun CustomerQuestion(onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        PantrixText(
            cartWords.current.signInFirst,
            style = type.title,
            role = TextRole.Heading(level = 2)
        )
        Why()
        ChooseButton(onAction)
    }
}

@Composable
private fun Why() = PantrixText(
    cartWords.current.signInWords,
    style = type.body.copy(lineHeight = 22.sp),
    color = PantrixTheme.colors.textSecondary
)

@Composable
private fun ChooseButton(onAction: (Action) -> Unit) = MainButton(
    cartWords.current.chooseCustomer,
    { onAction(Action.Open(Effect.SignIn)) },
    tagKey = "sign_in"
)
