package com.pantrixapp.raf.feature.product.pages.product.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.RafSheet
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.shelf.StandingBay
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Added
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * Says what went into the cart, and asks where to go from here.
 *
 * @param added What went in, or null where the sheet is closed.
 */
@Composable
internal fun AddedSheet(added: Added?, onAction: (Action) -> Unit) {
    // What it said stays on it while it leaves.
    var last by remember { mutableStateOf(added) }
    if (added != null) last = added
    val shown = last ?: return
    RafSheet(
        visible = added != null,
        onDismiss = { onAction(Action.CloseAdded) },
        // Where none went in, the cart had all there are.
        title = with(productWords.current) { if (shown.quantity == 0) alreadyInCart else inCart },
        tagKey = "added"
    ) {
        AddedWords(shown, onAction)
    }
}

/** What the sheet holds under its title. */
@Composable
internal fun AddedWords(added: Added, onAction: (Action) -> Unit) {
    val quiet = PantrixTheme.colors.textSecondary
    Column(
        Modifier.fillMaxWidth().padding(horizontal = PantrixTheme.spacing.xl).padding(top = PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StandingBay(
                added.product.photo,
                added.product.tone,
                StandingSize.Height(0.9f),
                Modifier.size(72.dp),
                isSmall = true,
                shape = PantrixTheme.shapes.md
            )
            Column(Modifier.weight(1f)) {
                PantrixText(added.product.name, style = type.subtitle)
                PantrixText(added.what(), style = type.footnote, color = quiet)
            }
            Box(
                Modifier.size(32.dp).background(PantrixTheme.colors.primary.color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                PantrixIcon(RafIcons.Check, null, size = 18.dp, tint = PantrixTheme.colors.primary.onColor)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val count = added.cart.count
            PantrixText(
                productWords.current.inTheCart(count, PantrixTheme.strings.number(count)),
                Modifier.weight(1f),
                style = type.body,
                color = quiet
            )
            PantrixText(added.cart.total.text(), style = type.price, tagKey = "cart_total")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixButton(
                text = productWords.current.keepShopping,
                onClick = { onAction(Action.Open(Effect.Shop)) },
                modifier = Modifier.weight(1f),
                variant = ButtonVariant.Outline,
                fullWidth = true,
                style = TightStyle,
                colors = quietButtonColors(),
                tagKey = "keep_shopping"
            )
            PantrixButton(
                text = productWords.current.goToCart,
                onClick = { onAction(Action.Open(Effect.Cart)) },
                modifier = Modifier.weight(1f),
                fullWidth = true,
                style = TightStyle,
                tagKey = "go_to_cart"
            )
        }
    }
}

/** What went in: fewer than asked for, or none, where the cart holds all the shop has. */
@Composable
private fun Added.what(): String = if (quantity == 0) {
    productWords.current.allInCart
} else {
    productWords.current.numberForPrice(
        number = PantrixTheme.strings.number(quantity),
        price = (product.price * quantity).text()
    )
}

/** Two buttons share the sheet's width, and their words need it. */
private val TightStyle = ButtonStyle(medium = ButtonSizeStyle(horizontalPadding = 12.dp))
