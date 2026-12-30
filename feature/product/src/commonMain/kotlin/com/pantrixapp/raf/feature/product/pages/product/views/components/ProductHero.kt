package com.pantrixapp.raf.feature.product.pages.product.views.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.BackSquare
import com.pantrixapp.raf.core.designsystem.parts.SearchButton
import com.pantrixapp.raf.core.designsystem.parts.SquareButton
import com.pantrixapp.raf.core.designsystem.parts.title
import com.pantrixapp.raf.core.designsystem.shelf.StandingBay
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.line
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.testing.pantrixTestTag
import com.pantrixui.foundation.theme.PantrixTheme

/** Which corners of the picture are round. */
internal enum class HeroCorners(val shape: Shape) {
    /** Those at the foot: the picture reaches the window's top. */
    Below(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)),
    All(RoundedCornerShape(24.dp)),
    None(RectangleShape)
}

/**
 * The product on its board, with the way back over it. A press on it opens the picture.
 *
 * @param share How much of the picture's height the product stands in.
 * @param buttonsTop How far under the picture's top the buttons are.
 * @param showsCart Whether the way to the cart is over it too: where no bar has it.
 */
@Composable
internal fun ProductHero(
    state: State,
    corners: HeroCorners,
    share: Float,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    buttonsTop: Dp = PantrixTheme.spacing.md,
    showsBack: Boolean = true,
    showsCart: Boolean = false
) {
    val product = state.product.valueOrNull
    Box(modifier) {
        val spoken = product?.let { productWords.current.lookCloser(it.name) }
        val press = if (spoken == null) {
            Modifier
        } else {
            Modifier
                .clickable(role = Role.Button) { onAction(Action.OpenPhoto) }
                .semantics { contentDescription = spoken }
                .pantrixTestTag("photo")
        }
        StandingBay(
            product?.photo,
            product?.tone,
            StandingSize.Height(share),
            Modifier.fillMaxSize().clip(corners.shape).then(press),
            top = 12.dp
        )
        if (showsBack) {
            val side = if (corners == HeroCorners.Below) PantrixTheme.spacing.xl else 14.dp
            Row(
                Modifier.fillMaxWidth().padding(start = side, top = buttonsTop, end = side),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BackSquare({ onAction(Action.Open(Effect.Back)) })
                if (showsCart) CartSquare(state.cartCount, { onAction(Action.Open(Effect.Cart)) })
            }
        }
    }
}

@Composable
private fun CartSquare(count: Int, onClick: () -> Unit) {
    SquareButton(
        icon = RafIcons.Bag,
        label = productWords.current.cart(count, PantrixTheme.strings.number(count)),
        onClick = onClick,
        tagKey = "cart",
        count = count
    )
}

/** Where the product is in the shop, and the search, over a wide page. */
@Composable
internal fun ProductPath(state: State, onAction: (Action) -> Unit) {
    val quiet = PantrixTheme.colors.textSecondary
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackSquare({ onAction(Action.Open(Effect.Back)) })
        state.product.valueOrNull?.let { product ->
            PantrixText(product.category.title(), style = type.line, color = quiet)
            PantrixText("/", style = type.line, color = quiet, role = TextRole.Decorative)
            PantrixText(product.name, style = type.strongBody, maxLines = 1)
        }
        Spacer(Modifier.weight(1f))
        SearchButton(48.dp, { onAction(Action.Open(Effect.Search)) }, Modifier.widthIn(max = 340.dp))
    }
}
