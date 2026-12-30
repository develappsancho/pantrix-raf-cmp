package com.pantrixapp.raf.feature.product.pages.product.views.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.QuantityStepper
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.line
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Availability
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Action
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.Effect
import com.pantrixapp.raf.feature.product.pages.product.ProductContract.State
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.data.listitem.ListItemDivider
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * The product's name, its price and what is said about it, or bars in their place while it loads.
 *
 * @param showsDetails Whether what follows from buying it, and the way to its reviews, are here: where the page does
 *   not have them itself.
 */
@Composable
internal fun ProductWords(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    showsDetails: Boolean = true
) {
    val product = state.product.valueOrNull
    if (product == null) {
        WaitingWords(modifier, showsDetails)
        return
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PartGap)) {
        NameAndPrice(product)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        ) {
            RatingFact(product)
            StockFact(product.availability)
        }
        PantrixText(product.summary, style = type.body, color = PantrixTheme.raf.reading)
        if (showsDetails) Details(product, onAction)
    }
}

/** The price stands at the end of the name's line, or under it where the line has no room for both. */
@Composable
private fun NameAndPrice(product: Product) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
    ) {
        Column(
            Modifier.padding(end = PantrixTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        ) {
            PantrixText(product.name, style = type.headline, role = TextRole.Heading(level = 1))
            PantrixText(product.category.described(), style = type.line, color = PantrixTheme.colors.textSecondary)
        }
        PantrixText(product.price.text(), style = type.headline, tagKey = "price")
    }
}

/** What a product's page calls the shelf it is from. */
@Composable
private fun ProductCategory.described(): String = when (this) {
    ProductCategory.Kitchen -> productWords.current.kitchen
    ProductCategory.Home -> productWords.current.home
}

@Composable
private fun RatingFact(product: Product) {
    val count = product.reviews.size
    Fact {
        PantrixIcon(RafIcons.Star, contentDescription = null, size = 16.dp, tint = PantrixTheme.raf.star)
        PantrixText(product.writtenRating(), style = type.label)
        PantrixText(
            productWords.current.reviewsCount(count, PantrixTheme.strings.number(count)),
            style = type.label.copy(fontWeight = FontWeight.Medium),
            color = PantrixTheme.colors.textSecondary
        )
    }
}

/** The rating with its one digit after the point: `3.6`. */
@Composable
internal fun Product.writtenRating(): String =
    PantrixTheme.strings.decimal(shownRating, fractionDigits = 1, minFractionDigits = 1)

@Composable
private fun StockFact(availability: Availability) {
    val (words, dot) = when (availability) {
        Availability.Plenty -> return

        Availability.SoldOut -> productWords.current.soldOut to PantrixTheme.colors.danger.color

        is Availability.Few -> {
            val count = PantrixTheme.strings.number(availability.count)
            productWords.current.few(availability.count, count) to PantrixTheme.raf.few
        }
    }
    Fact {
        Dot(dot)
        PantrixText(words, style = type.label, tagKey = "stock")
    }
}

@Composable
private fun Dot(color: Color) = Box(Modifier.size(8.dp).background(color, CircleShape))

/** Something short that is so about the product. */
@Composable
private fun Fact(content: @Composable RowScope.() -> Unit) {
    val shape = PantrixTheme.shapes.sm
    Row(
        Modifier
            .heightIn(min = FactHeight)
            .background(PantrixTheme.colors.surface, shape)
            .border(1.dp, PantrixTheme.colors.border, shape)
            .padding(horizontal = 14.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun Details(product: Product, onAction: (Action) -> Unit) {
    ListCard {
        PantrixListItem(
            headline = productWords.current.delivery,
            supportingText = productWords.current.freeDelivery,
            leading = { IconSquare(RafIcons.Truck) },
            divider = ListItemDivider.Full,
            headlineStyle = type.strongBody,
            supportingTextStyle = type.footnote,
            tagKey = "delivery"
        )
        PantrixListItem(
            headline = productWords.current.reviewsAndMeasures,
            trailing = { RowArrow() },
            onClick = { onAction(Action.Open(Effect.Reviews(product.id))) },
            headlineStyle = type.strongBody,
            tagKey = "reviews"
        )
    }
}

@Composable
private fun WaitingWords(modifier: Modifier, showsDetails: Boolean) {
    val waiting = productWords.current.loading
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    Column(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = waiting },
        verticalArrangement = Arrangement.spacedBy(PartGap)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                WaitingBar(Modifier.size(150.dp, 28.dp))
                WaitingBar(Modifier.size(110.dp, 14.dp))
            }
            WaitingBar(Modifier.size(96.dp, 28.dp))
        }
        Row(horizontalArrangement = gap) {
            WaitingBar(Modifier.size(124.dp, FactHeight), PantrixTheme.shapes.sm)
            WaitingBar(Modifier.size(116.dp, FactHeight), PantrixTheme.shapes.sm)
        }
        Column(verticalArrangement = gap) {
            listOf(1f, 0.92f, 0.6f).forEach { WaitingBar(Modifier.fillMaxWidth(it).height(14.dp)) }
        }
        if (showsDetails) WaitingBar(Modifier.fillMaxWidth().height(112.dp), PantrixTheme.shapes.xl)
    }
}

/** How many, and into the cart with them. */
@Composable
internal fun ProductButtons(state: State, onAction: (Action) -> Unit, modifier: Modifier = Modifier) {
    val product = state.product.valueOrNull
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (product?.availability) {
            null -> WaitingBar(Modifier.fillMaxWidth().height(54.dp), PantrixTheme.shapes.lg)

            Availability.SoldOut -> PantrixButton(
                text = with(productWords.current) { if (state.isAwaited) awaited else tellMe },
                onClick = { onAction(Action.AwaitStock) },
                variant = ButtonVariant.Outline,
                enabled = !state.isAwaited,
                fullWidth = true,
                leadingIcon = {
                    PantrixIcon(if (state.isAwaited) RafIcons.Check else RafIcons.Clock, null, size = 20.dp)
                },
                colors = quietButtonColors(),
                tagKey = "tell_me"
            )

            else -> {
                QuantityStepper(state.quantity, state.most, { onAction(Action.Fewer) }, { onAction(Action.More) })
                PantrixButton(
                    text = productWords.current.addToCart,
                    onClick = { onAction(Action.AddToCart) },
                    modifier = Modifier.weight(1f),
                    fullWidth = true,
                    tagKey = "add_to_cart"
                )
            }
        }
    }
}

private val PartGap = 18.dp
private val FactHeight = 36.dp
