package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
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
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole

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
 * One of the shop's shelves, with a product that stands for it.
 *
 * @param count How many products it has.
 * @param product What stands for it: [ProductCategory.face].
 */
@Composable
fun CategoryTile(
    category: ProductCategory,
    count: Int,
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
            if (product != null) {
                StandingProduct(product.photo, Modifier.fillMaxSize(), middle = BESIDE_THE_WORDS) { room ->
                    faceSize(product.photo, room)
                }
            }
            Column(Modifier.padding(horizontal = 14.dp, vertical = PantrixTheme.spacing.md)) {
                PantrixText(category.title(), style = type.strongBody)
                PantrixText(
                    shopWords.current.products(count, PantrixTheme.strings.number(count)),
                    style = type.footnote
                )
            }
        }
    }
}

/** What the shop calls the shelf. */
@Composable
fun ProductCategory.title(): String = when (this) {
    ProductCategory.Kitchen -> shopWords.current.kitchen
    ProductCategory.Home -> shopWords.current.home
}

private fun Density.faceSize(photo: ProductPhoto, room: Size): Size {
    val height = minOf(FaceHeight.toPx(), FaceWidth.toPx() / photo.aspect, room.height)
    return Size(height * photo.aspect, height)
}

private const val BESIDE_THE_WORDS = 0.74f
private val FaceHeight = 88.dp
private val FaceWidth = 104.dp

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
