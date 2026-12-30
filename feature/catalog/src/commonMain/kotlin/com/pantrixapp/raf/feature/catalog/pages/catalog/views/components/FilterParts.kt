package com.pantrixapp.raf.feature.catalog.pages.catalog.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ChoiceSheet
import com.pantrixapp.raf.core.designsystem.parts.LinkButton
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.MainButton
import com.pantrixapp.raf.core.designsystem.parts.StepSlider
import com.pantrixapp.raf.core.designsystem.parts.SwitchLine
import com.pantrixapp.raf.core.designsystem.parts.chipColors
import com.pantrixapp.raf.core.designsystem.parts.quietButtonColors
import com.pantrixapp.raf.core.designsystem.parts.rememberLast
import com.pantrixapp.raf.core.designsystem.parts.roundText
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.price
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.domain.ProductFilter
import com.pantrixapp.raf.feature.catalog.catalogWords
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Action
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.Sheet
import com.pantrixapp.raf.feature.catalog.pages.catalog.CatalogContract.State
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.chip.PantrixChoiceChip
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.adaptive.isNarrow
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.theme.PantrixTheme

/** What the list is filtered by, over the list. It holds once it is taken. */
@Composable
internal fun FilterSheet(state: State, onAction: (Action) -> Unit) {
    val sheet = rememberLast(state.sheet as? Sheet.Filter)
    val count = rememberLast(state.draftCount.takeIf { state.sheet is Sheet.Filter }) ?: 0
    val window = PantrixTheme.window
    ChoiceSheet(
        visible = state.sheet is Sheet.Filter,
        onDismiss = { onAction(Action.CloseSheet) },
        title = catalogWords.current.filter,
        tagKey = "filter",
        foot = {
            Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
                PantrixButton(
                    catalogWords.current.clear,
                    { onAction(Action.SetFilter(ProductFilter())) },
                    Modifier.weight(1f),
                    variant = ButtonVariant.Outline,
                    fullWidth = true,
                    style = Tight,
                    colors = quietButtonColors(),
                    tagKey = "clear"
                )
                MainButton(
                    catalogWords.current.show(count, PantrixTheme.strings.number(count)),
                    { onAction(Action.TakeDraft) },
                    tagKey = "apply",
                    Modifier.weight(1f),
                    style = Tight
                )
            }
        }
    ) {
        if (sheet != null) {
            FilterChoices(
                filter = sheet.draft,
                priceSteps = state.priceSteps,
                gap = if (window.isNarrow) {
                    18.dp
                } else if (window.isShort) {
                    12.dp
                } else {
                    24.dp
                },
                onChange = { onAction(Action.Draft(Sheet.Filter(it))) },
                isTight = window.isShort
            )
        }
    }
}

/** Two buttons share the sheet's width, and their words need it. */
private val Tight = ButtonStyle(medium = ButtonSizeStyle(horizontalPadding = 12.dp))

/** The filter as it stays beside a list: what is chosen in it holds at once. */
@Composable
internal fun FilterCard(state: State, onAction: (Action) -> Unit) {
    ListCard {
        Column(Modifier.padding(PantrixTheme.spacing.xl), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                PantrixText(
                    catalogWords.current.filter,
                    Modifier.weight(1f),
                    style = type.subtitle,
                    role = TextRole.Heading(level = 2)
                )
                if (!state.filter.isEmpty) {
                    LinkButton(
                        catalogWords.current.clear,
                        { onAction(Action.SetFilter(ProductFilter())) },
                        tagKey = "clear_filter"
                    )
                }
            }
            FilterChoices(
                state.filter,
                state.priceSteps,
                gap = 22.dp,
                onChange = { onAction(Action.SetFilter(it)) }
            )
        }
    }
}

/**
 * What the list is filtered by.
 *
 * @param priceSteps The prices to choose the highest of, or null where all products cost the same.
 * @param gap The room between two of its parts.
 * @param isTight Whether what can be left out is, in a window as short as a phone on its side.
 */
@Composable
private fun FilterChoices(
    filter: ProductFilter,
    priceSteps: IntRange?,
    gap: Dp,
    onChange: (ProductFilter) -> Unit,
    isTight: Boolean = false
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        if (priceSteps != null) HighestPrice(filter, priceSteps, onChange, isTight)
        Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            Heading(catalogWords.current.rating)
            FlowRow(
                Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
            ) {
                listOf(null, 4, 3).forEach { rating ->
                    val isChosen = filter.leastRating == rating
                    PantrixChoiceChip(
                        ratingWords(rating),
                        selected = isChosen,
                        onSelect = { onChange(filter.copy(leastRating = rating)) },
                        leadingIcon = if (isChosen) RafIcons.Check else null,
                        colors = chipColors(),
                        tagKey = "rating_${rating ?: 0}"
                    )
                }
            }
        }
        SwitchLine(
            title = catalogWords.current.inStockOnly,
            words = if (isTight) null else catalogWords.current.inStockWords,
            isOn = filter.isInStockOnly,
            onChange = { onChange(filter.copy(isInStockOnly = it)) },
            tagKey = "in_stock"
        )
    }
}

@Composable
private fun HighestPrice(
    filter: ProductFilter,
    steps: IntRange,
    onChange: (ProductFilter) -> Unit,
    isTight: Boolean
) {
    val most = (filter.most?.wholeDollars ?: steps.last).coerceIn(steps)
    val words = catalogWords.current.priceMost(Money.ofDollars(most).roundText())
    Column(verticalArrangement = Arrangement.spacedBy(if (isTight) 0.dp else PantrixTheme.spacing.md)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Heading(catalogWords.current.price, Modifier.weight(1f))
            PantrixText(words, style = type.price, tagKey = "price_most")
        }
        StepSlider(
            value = most,
            onValueChange = { onChange(filter.copy(most = Money.ofDollars(it).takeIf { _ -> it != steps.last })) },
            range = steps,
            label = catalogWords.current.priceLabel,
            words = words,
            tagKey = "price"
        )
        if (!isTight) {
            // The slider tells its ends itself.
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(steps.first, steps.last).forEach { end ->
                    PantrixText(
                        Money.ofDollars(end).roundText(),
                        style = type.footnote,
                        color = PantrixTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun Heading(words: String, modifier: Modifier = Modifier) =
    PantrixText(words, modifier, style = type.strongBody, role = TextRole.Heading(level = 3))

/** A rating at the least, or that any will do. */
@Composable
internal fun ratingWords(rating: Int?): String = if (rating == null) {
    catalogWords.current.ratingAll
} else {
    catalogWords.current.ratingOver(PantrixTheme.strings.number(rating))
}
