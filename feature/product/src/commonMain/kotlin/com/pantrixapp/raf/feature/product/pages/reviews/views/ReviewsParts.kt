package com.pantrixapp.raf.feature.product.pages.reviews.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ListCard
import com.pantrixapp.raf.core.designsystem.parts.NamedRow
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.line
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductFacts
import com.pantrixapp.raf.domain.Returns
import com.pantrixapp.raf.domain.Review
import com.pantrixapp.raf.domain.Warranty
import com.pantrixapp.raf.feature.product.pages.product.views.components.writtenRating
import com.pantrixapp.raf.feature.product.productWords
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** What was written about a product. */
@Composable
internal fun ReviewsList(product: Product, modifier: Modifier = Modifier) {
    val count = product.reviews.size
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(
                productWords.current.reviews,
                Modifier.weight(1f),
                style = type.title,
                role = TextRole.Heading(level = 2)
            )
            PantrixIcon(RafIcons.Star, contentDescription = null, size = 16.dp, tint = PantrixTheme.raf.star)
            PantrixText(product.writtenRating(), style = type.strongBody)
            PantrixText(
                productWords.current.reviewsCount(count, PantrixTheme.strings.number(count)),
                style = type.line,
                color = PantrixTheme.colors.textSecondary
            )
        }
        if (product.reviews.isNotEmpty()) {
            ListCard {
                product.reviews.forEachIndexed { place, review ->
                    if (place > 0) PantrixHorizontalDivider()
                    ReviewRow(review)
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(review: Review) {
    Column(
        Modifier.fillMaxWidth().padding(PantrixTheme.spacing.lg).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PantrixText(review.author, Modifier.weight(1f), style = type.strongBody)
            Stars(review.rating)
        }
        PantrixText(review.words, style = type.line, color = PantrixTheme.raf.reading)
        PantrixText(review.date.written(), style = type.footnote, color = PantrixTheme.colors.textSecondary)
    }
}

/** How many of five stars someone gave. */
@Composable
private fun Stars(count: Int) {
    val spoken = productWords.current.stars(PantrixTheme.strings.number(count))
    Row(
        Modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (place in 1..MOST_STARS) {
            val tint = if (place <= count) PantrixTheme.raf.star else PantrixTheme.colors.border
            PantrixIcon(RafIcons.Star, contentDescription = null, size = 16.dp, tint = tint)
        }
    }
}

/** The day by the device's clock, in the theme's language: `April 30, 2025`. */
@Composable
private fun Instant.written(): String {
    val day = remember(this) { toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date }
    val strings = PantrixTheme.strings
    return productWords.current.date(
        day = strings.number(day.day),
        month = strings.longMonth(day.month.number),
        year = strings.number(day.year)
    )
}

/** The measures and the promises the server told of. What it left out is not shown. */
@Composable
internal fun FactsList(facts: ProductFacts, modifier: Modifier = Modifier) {
    val rows = listOf(
        productWords.current.width to facts.width?.centimetres(),
        productWords.current.height to facts.height?.centimetres(),
        productWords.current.depth to facts.depth?.centimetres(),
        productWords.current.weight to facts.weight?.let {
            productWords.current.kilograms(PantrixTheme.strings.decimal(it))
        },
        productWords.current.warranty to facts.warranty?.written(),
        productWords.current.returns to facts.returns?.written()
    ).filter { (_, value) -> value != null }
    if (rows.isEmpty()) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
        PantrixText(
            productWords.current.measures,
            style = type.title,
            role = TextRole.Heading(level = 2)
        )
        ListCard {
            rows.forEachIndexed { place, (name, value) ->
                if (place > 0) PantrixHorizontalDivider()
                NamedRow(name, value.orEmpty(), height = 50.dp)
            }
        }
    }
}

@Composable
private fun Double.centimetres(): String =
    productWords.current.centimetres(PantrixTheme.strings.decimal(this))

@Composable
private fun Warranty.written(): String = with(productWords.current) {
    when (this@written) {
        Warranty.None -> none
        Warranty.Lifetime -> forLife
        is Warranty.Weeks -> weeks(count, PantrixTheme.strings.number(count))
        is Warranty.Months -> months(count, PantrixTheme.strings.number(count))
        is Warranty.Years -> years(count, PantrixTheme.strings.number(count))
    }
}

@Composable
private fun Returns.written(): String = when (this) {
    Returns.None -> productWords.current.none
    is Returns.Days -> productWords.current.days(count, PantrixTheme.strings.number(count))
}

private const val MOST_STARS = 5
