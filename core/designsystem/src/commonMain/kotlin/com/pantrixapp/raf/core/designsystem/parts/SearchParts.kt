package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.shelf.StandingBay
import com.pantrixapp.raf.core.designsystem.shelf.StandingProduct
import com.pantrixapp.raf.core.designsystem.shelf.StandingSize
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.BayTone
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductCategory
import com.pantrixapp.raf.domain.ProductPhoto
import com.pantrixapp.raf.domain.ShopFailure
import com.pantrixui.components.container.alert.AlertStyle
import com.pantrixui.components.container.alert.AlertTone
import com.pantrixui.components.container.alert.PantrixAlert
import com.pantrixui.components.container.card.CardColors
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.inputs.textfield.PantrixTextField
import com.pantrixui.components.inputs.textfield.TextFieldColors
import com.pantrixui.components.inputs.textfield.TextFieldStyle
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole
import com.pantrixui.foundation.token.typography.TypeRole

/** What looks like the search field, and opens the page that has it. */
@Composable
fun SearchButton(height: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PantrixCard(
        modifier = modifier.fillMaxWidth(),
        variant = CardVariant.Outlined,
        onClick = onClick,
        shape = PantrixTheme.shapes.lg,
        colors = CardColors(container = PantrixTheme.colors.surface, border = PantrixTheme.colors.border),
        contentPadding = PaddingValues(horizontal = PantrixTheme.spacing.lg),
        contentDescription = shopWords.current.search,
        tagKey = "search"
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = height),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(RafIcons.Search, null, size = 20.dp, tint = PantrixTheme.colors.textSecondary)
            PantrixText(
                shopWords.current.searchHint,
                style = type.body.copy(fontWeight = FontWeight.Medium, lineHeight = 20.sp),
                color = PantrixTheme.colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * The field a product is looked for in.
 *
 * @param query What stands in it.
 * @param onSearch Called as the keyboard's button asks for it.
 */
@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit, modifier: Modifier = Modifier) {
    PantrixTextField(
        state = rememberFieldText(query, onQueryChange),
        modifier = modifier.fillMaxWidth(),
        placeholder = shopWords.current.searchAsk,
        leadingIcon = { PantrixIcon(RafIcons.Search, contentDescription = null, size = 18.dp) },
        showClearButton = true,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
        onKeyboardAction = { onSearch() },
        style = SearchFieldStyle,
        colors = TextFieldColors(
            container = PantrixTheme.colors.surface,
            border = PantrixTheme.colors.border,
            focusedBorder = PantrixTheme.colors.primary.color,
            icon = PantrixTheme.colors.textPrimary
        ),
        contentDescription = shopWords.current.search,
        tagKey = "query"
    )
}

private val SearchFieldStyle = TextFieldStyle(
    shape = ShapeRole.Medium,
    height = 44.dp,
    horizontalPadding = 12.dp,
    iconPadding = 8.dp,
    iconSize = IconSizeSpec.Fixed(18.dp),
    borderWidth = 2.dp,
    focusedBorderWidth = 2.dp,
    textRole = TypeRole.Body,
    textWeight = FontWeight.SemiBold
)

/**
 * One of the shop's shelves, with a product that stands for it.
 *
 * @param count How many products it has, or null while they are on their way.
 * @param product What stands for it: [ProductCategory.face].
 */
@Composable
fun CategoryTile(
    category: ProductCategory,
    count: Int?,
    product: Product?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tone = when (category) {
        ProductCategory.Kitchen -> BayTone.Sage
        ProductCategory.Home -> BayTone.Butter
    }
    PantrixCard(
        modifier = modifier,
        variant = CardVariant.Filled,
        onClick = onClick,
        colors = CardColors(container = PantrixTheme.raf[tone], content = PantrixTheme.raf.onBay),
        contentPadding = PaddingValues(),
        tagKey = "category_${category.name.lowercase()}"
    ) {
        StandingBay(photo = null, tone = tone, size = StandingSize.Height(0f), Modifier.fillMaxSize()) {
            if (product != null) Face(product.photo)
            Column(Modifier.padding(horizontal = 14.dp, vertical = PantrixTheme.spacing.md)) {
                PantrixText(category.title(), style = type.strongBody)
                if (count != null) {
                    PantrixText(
                        shopWords.current.products(count, PantrixTheme.strings.number(count)),
                        style = type.footnote
                    )
                }
            }
        }
    }
}

/**
 * The product that stands for a shelf. A low tile is a wide one, and its product stands at the end, beside the words.
 * In a higher one it stands under them, or beside them where it is as high as they are.
 */
@Composable
private fun Face(photo: ProductPhoto) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isLow = maxHeight < 120.dp
        val middle = when {
            isLow -> 0.74f
            photo.aspect > 1 -> 0.5f
            else -> 0.68f
        }
        StandingProduct(photo, Modifier.fillMaxSize(), middle) { room ->
            val high = if (isLow) 88.dp.toPx() else room.height * 0.87f
            val wide = if (isLow) 104.dp.toPx() else 112.dp.toPx()
            val height = minOf(high, wide / photo.aspect, room.height)
            Size(height * photo.aspect, height)
        }
    }
}

/** What the shop calls the shelf. */
@Composable
fun ProductCategory.title(): String = when (this) {
    ProductCategory.Kitchen -> shopWords.current.kitchen
    ProductCategory.Home -> shopWords.current.home
}

/**
 * Says that what is shown is what the device kept.
 *
 * @param why Why the server was not the one to answer.
 */
@Composable
fun OlderShelfNotice(why: ShopFailure, modifier: Modifier = Modifier) {
    val reason = when (why) {
        ShopFailure.Offline -> shopWords.current.offline
        ShopFailure.Unavailable, ShopFailure.Server, ShopFailure.NotFound -> shopWords.current.busy
    }
    val message = buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(reason) }
        append(" ")
        append(shopWords.current.olderShelf)
    }
    PantrixAlert(
        message = message,
        modifier = modifier,
        tone = AlertTone.Neutral,
        icon = RafIcons.CloudOff,
        style = NoticeStyle,
        textStyle = type.footnote,
        tagKey = "older"
    )
}

/** The form of what is said over a shelf, in the search field's place and as high as it. */
val NoticeStyle: AlertStyle = AlertStyle(
    shape = ShapeRole.Large,
    contentGap = 12.dp,
    horizontalPadding = 16.dp,
    verticalPadding = 15.dp,
    iconSize = IconSizeSpec.Fixed(22.dp)
)
