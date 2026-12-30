package com.pantrixapp.raf.feature.catalog.pages.catalog.views.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ChoiceLine
import com.pantrixapp.raf.core.designsystem.parts.ChoiceSheet
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.chipColors
import com.pantrixapp.raf.core.designsystem.parts.filledChipColors
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.parts.roundText
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.domain.ProductOrder
import com.pantrixapp.raf.feature.catalog.catalogWords
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixui.components.elements.chip.PantrixChip
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What the list is ordered by: the chip that opens the choice, and a few others that are one press away. Where a filter
 * holds, its parts come first, each to be taken away by itself.
 *
 * @param margin How far in the row begins. It scrolls up to the page's edges.
 * @param end The same for its end.
 * @param showsFilter Whether the filter's parts are shown. Where the filter itself stands beside the list they are not.
 */
@Composable
internal fun OrderChips(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    margin: Dp = 0.dp,
    end: Dp = margin,
    showsFilter: Boolean = true
) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).padding(start = margin, end = end),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        if (showsFilter && !state.filter.isEmpty) FilterParts(state.filter, onAction)
        OrderChip(state, onAction)
        Quick.filter { it != state.order }.forEach { order ->
            PantrixChip(
                order.title(),
                { onAction(Action.SetOrder(order)) },
                colors = chipColors(),
                tagKey = "order_${order.key}"
            )
        }
    }
}

/** Those offered beside the one that holds. */
private val Quick = listOf(ProductOrder.Popular, ProductOrder.Cheapest, ProductOrder.BestRated)

/** What the filter lets through, part by part: a press takes the part away. */
@Composable
private fun FilterParts(filter: ProductFilter, onAction: (Action) -> Unit) {
    filter.most?.let { most ->
        FilterPart(catalogWords.current.priceUnder(most.roundText()), "price") {
            onAction(Action.SetFilter(filter.copy(most = null)))
        }
    }
    filter.leastRating?.let { least ->
        FilterPart(ratingWords(least), "rating") { onAction(Action.SetFilter(filter.copy(leastRating = null))) }
    }
    if (filter.isInStockOnly) {
        FilterPart(catalogWords.current.inStock, "stock") {
            onAction(Action.SetFilter(filter.copy(isInStockOnly = false)))
        }
    }
    PantrixChip(
        catalogWords.current.clear,
        { onAction(Action.SetFilter(ProductFilter())) },
        colors = chipColors(),
        tagKey = "clear_filter"
    )
}

@Composable
private fun FilterPart(words: String, tagKey: String, onRemove: () -> Unit) =
    PantrixChip(words, onClick = null, onRemove = onRemove, colors = filledChipColors(), tagKey = tagKey)

/** Says what the list is ordered by, and opens the choice. */
@Composable
internal fun OrderChip(state: State, onAction: (Action) -> Unit) {
    val hint = catalogWords.current.opensOrder
    PantrixChip(
        state.order.title(),
        { onAction(Action.OpenOrder) },
        Modifier.semantics { onClick(label = hint, action = null) },
        colors = filledChipColors(),
        leading = { PantrixIcon(RafIcons.Sort, contentDescription = null, size = 18.dp) },
        tagKey = "order"
    )
}

/** Opens the filter, and is filled while one holds. */
@Composable
internal fun FilterChip(state: State, onAction: (Action) -> Unit) {
    PantrixChip(
        catalogWords.current.filter,
        { onAction(Action.OpenFilter) },
        colors = if (state.filter.isEmpty) chipColors() else filledChipColors(),
        tagKey = "filter"
    )
}

/** The ways to order the list, over the list. The chosen one holds once it is taken. */
@Composable
internal fun OrderSheet(state: State, onAction: (Action) -> Unit) {
    val sheet = rememberLast(state.sheet as? Sheet.Order)
    ChoiceSheet(
        visible = state.sheet is Sheet.Order,
        onDismiss = { onAction(Action.CloseSheet) },
        title = catalogWords.current.orderBy,
        tagKey = "order",
        foot = { MainButton(catalogWords.current.apply, { onAction(Action.TakeDraft) }, tagKey = "apply") }
    ) {
        Column(Modifier.selectableGroup()) {
            ProductOrder.entries.forEach { order ->
                ChoiceLine(
                    order.title(),
                    isChosen = order == sheet?.draft,
                    onClick = { onAction(Action.Draft(Sheet.Order(order))) },
                    tagKey = "order_${order.key}"
                )
            }
        }
    }
}

@Composable
private fun ProductOrder.title(): String = when (this) {
    ProductOrder.Popular -> catalogWords.current.popular
    ProductOrder.Cheapest -> catalogWords.current.cheapest
    ProductOrder.Dearest -> catalogWords.current.dearest
    ProductOrder.BestRated -> catalogWords.current.bestRated
    ProductOrder.Name -> catalogWords.current.byName
}
