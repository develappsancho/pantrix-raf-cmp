package com.pantrixapp.raf.core.designsystem.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductPhoto
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * A product on the shelf, with its name and its price: one button.
 *
 * @param size How large the product stands in it.
 * @param tone Its colour.
 * @param isNarrow Whether the product's short name is written.
 */
@Composable
fun Bay(
    product: Product,
    size: StandingSize,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: BayTone = product.tone,
    isNarrow: Boolean = false
) {
    val price = product.price.text()
    PantrixCard(
        modifier = modifier,
        variant = CardVariant.Filled,
        onClick = onClick,
        shape = PantrixTheme.shapes.md,
        colors = CardColors(container = PantrixTheme.raf[tone], content = PantrixTheme.raf.onBay),
        contentPadding = PaddingValues(),
        contentDescription = "${product.name}, $price",
        tagKey = "product_${product.id.number}"
    ) {
        Box(Modifier.fillMaxSize()) {
            StandingProduct(product.photo, size, under = ShelfMeasures.Label, Modifier.fillMaxSize())
            // The card says the two already. iOS would say them after its name once more: Pantrix UI finding 11.
            val words = Modifier.clearAndSetSemantics {}
            Column(words.padding(horizontal = PantrixTheme.spacing.md).padding(top = ShelfMeasures.Board)) {
                PantrixText(
                    if (isNarrow) product.shortName else product.name,
                    style = type.strongFootnote,
                    maxLines = 1
                )
                PantrixText(price, style = type.footnote, maxLines = 1)
            }
        }
    }
}

/**
 * A bay with nothing in it: what loads, and what is missing.
 *
 * @param tone Its colour, or null for one that has none yet.
 * @param icon What stands in it instead of a product.
 */
@Composable
fun EmptyBay(modifier: Modifier = Modifier, tone: BayTone? = null, icon: ImageVector? = null) {
    Box(modifier.background(tone.ground(), PantrixTheme.shapes.md), contentAlignment = Alignment.Center) {
        icon?.let { PantrixIcon(it, contentDescription = null, size = 34.dp, tint = PantrixTheme.colors.textPrimary) }
    }
}

/**
 * A product by itself on a board of wood: a product's page, a tile of a list.
 *
 * @param photo The product's picture, or null while it is not known.
 * @param tone The colour behind it, or null while it is not known.
 * @param size How large the product stands in it.
 * @param top The room at its top that the product keeps out of.
 * @param isSmall Whether it is a small one, whose board is thinner.
 * @param over What lies over the picture.
 */
@Composable
fun StandingBay(
    photo: ProductPhoto?,
    tone: BayTone?,
    size: StandingSize,
    modifier: Modifier = Modifier,
    top: Dp = 0.dp,
    isSmall: Boolean = false,
    shape: Shape = RectangleShape,
    over: @Composable BoxScope.() -> Unit = {}
) {
    Column(modifier.clip(shape)) {
        Box(Modifier.fillMaxWidth().weight(1f).background(tone.ground())) {
            if (photo != null) StandingProduct(photo, size, under = top, Modifier.fillMaxSize())
            over()
        }
        Spacer(
            Modifier.fillMaxWidth()
                .height(if (isSmall) ThinBoard else ShelfMeasures.Board)
                .background(PantrixTheme.raf.wood)
        )
    }
}

@Composable
private fun BayTone?.ground() = if (this == null) PantrixTheme.colors.neutral.container else PantrixTheme.raf[this]

private val ThinBoard = 6.dp
