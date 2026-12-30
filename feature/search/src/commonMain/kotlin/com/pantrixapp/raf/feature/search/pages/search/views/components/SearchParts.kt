package com.pantrixapp.raf.feature.search.pages.search.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.common.mvi.valueOrNull
import com.pantrixapp.raf.core.designsystem.parts.CategoryTile
import com.pantrixapp.raf.core.designsystem.parts.EmptyShelfMessage
import com.pantrixapp.raf.core.designsystem.parts.LinkButton
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.ProductThumb
import com.pantrixapp.raf.core.designsystem.parts.RowArrow
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.domain.SearchWords
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Action
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.Effect
import com.pantrixapp.raf.feature.search.pages.search.SearchContract.State
import com.pantrixapp.raf.feature.search.searchWords
import com.pantrixui.components.data.listitem.ListItemDivider
import com.pantrixui.components.data.listitem.ListItemSizeStyle
import com.pantrixui.components.data.listitem.ListItemStyle
import com.pantrixui.components.data.listitem.PantrixListItem
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.spinner.PantrixSpinner
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.typography.TypeRole

/** How high the line over the last searches is, which has a button in it. */
internal val LineHeight = 32.dp

@Composable
private fun Heading(words: String, modifier: Modifier = Modifier) =
    PantrixText(words, modifier, style = type.subtitle, role = TextRole.Heading(level = 2))

/** What was looked for on this device, each one press away. */
@Composable
internal fun Recents(
    searches: List<String>,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        Row(Modifier.fillMaxWidth().height(LineHeight), verticalAlignment = Alignment.CenterVertically) {
            Heading(searchWords.current.recents, Modifier.weight(1f))
            LinkButton(searchWords.current.clear, onClear, tagKey = "clear_recents")
        }
        ListCard {
            searches.forEachIndexed { place, words ->
                val ink = PantrixTheme.colors.textPrimary
                PantrixListItem(
                    headline = words,
                    leading = { PantrixIcon(RafIcons.Clock, null, size = 20.dp, tint = ink) },
                    trailing = { PantrixIcon(RafIcons.Arrow, null, size = 18.dp, tint = ink) },
                    onClick = { onSearch(words) },
                    divider = if (place == searches.lastIndex) ListItemDivider.None else ListItemDivider.Full,
                    style = ListItemStyle(medium = ListItemSizeStyle(oneLineHeight = 52.dp)),
                    headlineStyle = type.strongBody,
                    headlineMaxLines = 1,
                    tagKey = "recent_$place"
                )
            }
        }
    }
}

/**
 * The shop's shelves, one press away.
 *
 * @param titleHeight How high its title's line is where it stands beside another, or null where it does not.
 */
@Composable
internal fun Shelves(
    state: State,
    onAction: (Action) -> Unit,
    modifier: Modifier = Modifier,
    titleHeight: Dp? = null
) {
    val gap = if (titleHeight == null) PantrixTheme.spacing.md else PantrixTheme.spacing.sm
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        Box(Modifier.heightIn(min = titleHeight ?: 0.dp), contentAlignment = Alignment.CenterStart) {
            Heading(searchWords.current.shelves)
        }
        Row(Modifier.height(150.dp), horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            ProductCategory.entries.forEach { category ->
                val products = state.shelves.valueOrNull?.filter { it.category == category }
                CategoryTile(
                    category,
                    count = products?.size,
                    product = products?.firstOrNull { it.id == category.face },
                    onClick = { onAction(Action.Open(Effect.Catalog(category))) },
                    Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

/** What someone may mean who is still typing, and the way to everything there is of it. */
@Composable
internal fun Suggestions(
    words: SearchWords,
    products: List<Product>,
    onOpen: (ProductId) -> Unit,
    onAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        if (products.isNotEmpty()) {
            ListCard {
                products.forEachIndexed { place, product ->
                    PantrixListItem(
                        headline = markedName(product.name, words),
                        supportingText = product.price.text(),
                        leading = { ProductThumb(product, 48.dp) },
                        trailing = { RowArrow() },
                        onClick = { onOpen(product.id) },
                        divider = if (place == products.lastIndex) ListItemDivider.None else ListItemDivider.Full,
                        style = ListItemStyle(medium = ListItemSizeStyle(twoLineHeight = 68.dp)),
                        headlineStyle = type.strongBody,
                        supportingTextStyle = type.footnote,
                        headlineMaxLines = 1,
                        tagKey = "product_${product.id.number}"
                    )
                }
            }
        }
        PantrixButton(
            searchWords.current.allResults(words.text),
            onAll,
            variant = ButtonVariant.Text,
            leadingIcon = { PantrixIcon(RafIcons.Search, contentDescription = null, size = 20.dp) },
            style = AllStyle,
            tagKey = "all"
        )
    }
}

private val AllStyle = ButtonStyle(
    medium = ButtonSizeStyle(
        height = 44.dp,
        horizontalPadding = 4.dp,
        iconSize = IconSizeSpec.Fixed(20.dp),
        labelRole = TypeRole.Body,
        labelWeight = FontWeight.SemiBold
    )
)

/** A name with what was typed marked in it. */
@Composable
private fun markedName(name: String, words: SearchWords): AnnotatedString {
    val mark = SpanStyle(color = PantrixTheme.raf.onMark, background = PantrixTheme.raf.mark)
    return buildAnnotatedString {
        append(name)
        words.placesIn(name).forEach { addStyle(mark, it.first, it.last + 1) }
    }
}

/** How many products were found. */
@Composable
internal fun CountLine(count: Int) {
    PantrixText(
        searchWords.current.found(count, PantrixTheme.strings.number(count)),
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = type.footnote,
        color = PantrixTheme.colors.textSecondary,
        tagKey = "count"
    )
}

/** That the answer is on its way, and where it takes long, that it still is. */
@Composable
internal fun WaitingLine(isSlow: Boolean) {
    Row(
        Modifier.heightIn(min = 20.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSlow) {
            PantrixSpinner(size = 20.dp, color = PantrixTheme.colors.primary.color, contentDescription = null)
        }
        PantrixText(
            if (isSlow) searchWords.current.stillLooking else searchWords.current.looking,
            style = type.footnote,
            color = PantrixTheme.colors.textSecondary,
            tagKey = "waiting"
        )
    }
}

@Composable
internal fun NothingFound(words: SearchWords, onShelves: () -> Unit) {
    EmptyShelfMessage(
        title = searchWords.current.none(words.text),
        words = searchWords.current.noneWords,
        icon = RafIcons.Search,
        button = searchWords.current.toShelves,
        onClick = onShelves,
        tagKey = "shelves"
    )
}

@Composable
internal fun NotSearched(onRetry: () -> Unit) {
    EmptyShelfMessage(
        title = searchWords.current.failed,
        words = searchWords.current.failedWords,
        icon = RafIcons.Close,
        button = searchWords.current.retry,
        onClick = onRetry,
        tagKey = "retry"
    )
}
