package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.shelf.StandingBay
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.Availability
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.a11y.rememberFocusRingVisible
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.color.LocalPantrixColors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNot

/**
 * A product in a list: standing in a bay of its own, with its name, its price and its rating under it.
 *
 * @param height How high its bay is.
 * @param isChosen Whether it is the one shown beside the list.
 * @param pointed What lies over the bay while a mouse rests on the product.
 */
@Composable
fun ProductTile(
    product: Product,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isChosen: Boolean = false,
    pointed: (@Composable BoxScope.() -> Unit)? = null
) {
    val source = remember { MutableInteractionSource() }
    val isPointedAt by source.collectIsHoveredAsState()
    // The keyboard's mark goes round the bay alone, as the chosen one's does: the library's goes round the words too.
    val isMarked = isChosen || rememberFocusRingVisible(source)
    val price = product.price.text()
    val isSoldOut = product.availability == Availability.SoldOut
    val rating = PantrixTheme.strings.decimal(product.shownRating, fractionDigits = 1, minFractionDigits = 1)
    val spoken = if (isSoldOut) {
        "${product.name}, $price, ${shopWords.current.soldOut}"
    } else {
        shopWords.current.productSpoken(product.name, price, rating)
    }
    val ring = PantrixTheme.colors.primary.color
    val withoutRing = PantrixTheme.colors.copy(focusRing = Color.Transparent)
    CompositionLocalProvider(LocalPantrixColors provides withoutRing) {
        PantrixCard(
            modifier = modifier
                .semantics { selected = isChosen }
                .drawBehind { if (isMarked) drawRing(ring, height.toPx()) },
            variant = CardVariant.Filled,
            onClick = onClick,
            shape = PantrixTheme.shapes.xl,
            colors = CardColors(container = Color.Transparent, content = PantrixTheme.colors.textPrimary),
            contentPadding = PaddingValues(),
            contentDescription = spoken,
            interactionSource = remember(source) { WithoutHover(source) },
            tagKey = "product_${product.id.number}"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                StandingBay(
                    product.photo,
                    product.tone,
                    // A tall product fills its bay by the bay's height, a wide one by its width.
                    if (product.photo.aspect > 1) StandingSize.Width(0.72f) else StandingSize.Height(0.84f),
                    Modifier.fillMaxWidth().height(height),
                    top = PantrixTheme.spacing.md,
                    shape = PantrixTheme.shapes.xl
                ) { if (isPointedAt) pointed?.invoke(this) }
                // The card says them already. iOS would say them after it once more: Pantrix UI finding 11.
                Column(Modifier.clearAndSetSemantics {}.padding(horizontal = PantrixTheme.spacing.xs)) {
                    PantrixText(product.name, style = type.strongBody, maxLines = 1)
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PantrixText(price, Modifier.weight(1f), style = type.price, maxLines = 1)
                        if (isSoldOut) {
                            PantrixText(
                                shopWords.current.soldOut,
                                style = type.footnote,
                                color = PantrixTheme.colors.danger.color,
                                maxLines = 1
                            )
                        } else {
                            PantrixIcon(RafIcons.Star, null, size = 16.dp, tint = PantrixTheme.raf.star)
                            PantrixText(
                                rating,
                                style = type.footnote,
                                color = PantrixTheme.colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Tells a card of everything but the mouse on it: its shade would lie under the words, and the bay says more. */
private class WithoutHover(source: MutableInteractionSource) : MutableInteractionSource by source {
    override val interactions: Flow<Interaction> = source.interactions.filterNot { it is HoverInteraction }
}

/** A line round the bay of a product, 3 from its edge. */
private fun DrawScope.drawRing(colour: Color, bay: Float) {
    val line = 3.dp.toPx()
    val out = line * 1.5f
    drawRoundRect(
        colour,
        topLeft = Offset(-out, -out),
        size = Size(size.width + out * 2, bay + out * 2),
        cornerRadius = CornerRadius(20.dp.toPx() + out),
        style = Stroke(line)
    )
}

/** A product in a small bay of its own, at the start of a row. */
@Composable
fun ProductThumb(product: Product?, size: Dp, modifier: Modifier = Modifier) {
    StandingBay(
        product?.photo,
        product?.tone,
        StandingSize.Height(0.95f),
        modifier.size(size),
        top = PantrixTheme.spacing.xs,
        isSmall = true,
        shape = PantrixTheme.shapes.sm
    )
}

/**
 * Products side by side in rows, or their places while they are on their way. It is what scrolls on its page.
 *
 * @param products What stands in it, or null while that is on its way.
 * @param columns How many stand in a row.
 * @param height How high each one's bay is.
 * @param chosen The one that is shown beside the list.
 * @param over What stands over the first row.
 * @param under What stands under the last.
 * @param pointed What lies over a product's bay while a mouse rests on it.
 */
@Composable
fun ProductGrid(
    products: List<Product>?,
    columns: Int,
    height: Dp,
    onOpen: (ProductId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    chosen: ProductId? = null,
    over: (@Composable () -> Unit)? = null,
    under: (@Composable () -> Unit)? = null,
    pointed: (@Composable BoxScope.(Product) -> Unit)? = null
) {
    val waiting = shopWords.current.loading
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        userScrollEnabled = products != null
    ) {
        if (over != null) line("over", over)
        if (products == null) {
            items(columns * WAITING_ROWS, key = { "waiting-$it" }) { place ->
                // What is on its way is said once.
                val said = if (place == 0) Modifier.semantics { contentDescription = waiting } else Modifier
                WaitingTile(height, said)
            }
        } else {
            items(products, key = { it.id.number }) { product ->
                ProductTile(
                    product,
                    height,
                    onClick = { onOpen(product.id) },
                    isChosen = product.id == chosen,
                    pointed = pointed?.let { over -> { over(product) } }
                )
            }
            if (under != null) line("under", under)
        }
    }
}

private fun LazyGridScope.line(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }

/** A product's place in a list while it is on its way. */
@Composable
private fun WaitingTile(height: Dp, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        WaitingBar(Modifier.fillMaxWidth().height(height), PantrixTheme.shapes.xl)
        Column(
            Modifier.padding(horizontal = PantrixTheme.spacing.xs).padding(top = PantrixTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            WaitingBar(Modifier.fillMaxWidth(0.7f).height(14.dp))
            WaitingBar(Modifier.fillMaxWidth(0.45f).height(14.dp))
        }
    }
}

private const val WAITING_ROWS = 3
