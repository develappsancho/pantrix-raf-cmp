package com.pantrixapp.raf.feature.catalog.pages.catalog.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.WaitingBar
import com.pantrixapp.raf.core.designsystem.parts.insideBars
import com.pantrixapp.raf.core.designsystem.parts.laidOutAtHeight
import com.pantrixapp.raf.core.designsystem.parts.title
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Availability
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.feature.catalog.catalogWords
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Added
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole
import com.pantrixui.foundation.token.typography.TypeRole

/** What the shop calls the shelf, or all of them. */
@Composable
internal fun ProductCategory?.shelfTitle(): String = this?.title() ?: catalogWords.current.allShelves

/** How many products the list has, or that they are on their way. */
@Composable
internal fun CountLine(state: State, modifier: Modifier = Modifier) {
    val count = state.shown?.size
    val words = catalogWords.current
    PantrixText(
        when {
            count == null -> words.loading
            state.filter.isEmpty -> words.count(count, PantrixTheme.strings.number(count))
            else -> words.countFiltered(count, PantrixTheme.strings.number(count))
        },
        modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = type.footnote,
        color = PantrixTheme.colors.textSecondary,
        maxLines = 1,
        tagKey = "count"
    )
}

/** Says under the last product that it is the last, and how many were seen. */
@Composable
internal fun EndOfShelf(category: ProductCategory?, count: Int) {
    val number = PantrixTheme.strings.number(count)
    val seen = when (category) {
        ProductCategory.Kitchen -> catalogWords.current.endKitchen(count, number)
        ProductCategory.Home -> catalogWords.current.endHome(count, number)
        null -> catalogWords.current.endAll(count, number)
    }
    Column(
        Modifier.fillMaxWidth().padding(vertical = PantrixTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PantrixText(catalogWords.current.end, style = type.strongBody, textAlign = TextAlign.Center)
        PantrixText(
            seen,
            style = type.footnote,
            color = PantrixTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun NotFetched(category: ProductCategory?, onRetry: () -> Unit) {
    val title = when (category) {
        ProductCategory.Kitchen -> catalogWords.current.failedKitchen
        ProductCategory.Home -> catalogWords.current.failedHome
        null -> catalogWords.current.failedAll
    }
    EmptyShelfMessage(
        title = title,
        words = catalogWords.current.failedWords,
        icon = RafIcons.Close,
        button = catalogWords.current.retry,
        onClick = onRetry,
        tagKey = "retry"
    )
}

@Composable
internal fun NoneFits(onAction: (Action) -> Unit) {
    EmptyShelfMessage(
        title = catalogWords.current.none,
        words = catalogWords.current.noneWords,
        icon = RafIcons.Sliders,
        button = catalogWords.current.clearFilter,
        onClick = { onAction(Action.SetFilter(ProductFilter())) },
        tagKey = "clear_filter"
    )
}

/** The place beside the list while the products are on their way. */
@Composable
internal fun WaitingPane() {
    val margin = PantrixTheme.spacing.xxl
    Column(
        Modifier
            .fillMaxSize()
            .padding(insideBars(margin, margin, margin, reachesStart = false))
            .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        WaitingBar(Modifier.fillMaxWidth().height(296.dp), PantrixTheme.shapes.xl)
        WaitingBar(Modifier.size(180.dp, 28.dp))
        WaitingBar(Modifier.size(120.dp, 14.dp))
        Spacer(Modifier.weight(1f))
        WaitingBar(Modifier.fillMaxWidth().height(54.dp), PantrixTheme.shapes.lg)
    }
}

/**
 * Puts one of a product in the cart from the list, over its bay while a mouse rests on it. A finger has the product's
 * page for it.
 *
 * @param added What was put in a moment ago, where it was this product.
 */
@Composable
internal fun BoxScope.QuickAdd(product: Product, added: Added?, onAdd: () -> Unit) {
    if (product.availability == Availability.SoldOut) return
    val words = catalogWords.current
    PantrixButton(
        text = when {
            added == null -> words.addToCart
            added.quantity > 0 -> words.inCart
            else -> words.allInCart
        },
        onClick = onAdd,
        modifier = Modifier.align(Alignment.TopCenter).padding(10.dp).laidOutAtHeight(38.dp),
        size = ButtonSize.Small,
        fullWidth = true,
        leadingIcon = {
            PantrixIcon(if (added == null) RafIcons.Plus else RafIcons.Check, contentDescription = null, size = 16.dp)
        },
        style = QuickStyle,
        // It lies on a bay, whose colours are light in the dark theme too.
        colors = ButtonColors(container = PantrixTheme.raf.onBay, content = Color.White),
        tagKey = "add_${product.id.number}"
    )
}

private val QuickStyle = ButtonStyle(
    shape = ShapeRole.Small,
    small = ButtonSizeStyle(
        height = 38.dp,
        horizontalPadding = 8.dp,
        iconSize = IconSizeSpec.Fixed(16.dp),
        labelRole = TypeRole.Footnote,
        labelWeight = FontWeight.SemiBold
    )
)
