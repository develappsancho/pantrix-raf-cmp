package com.pantrixapp.raf.feature.discover.pages.discover.views.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.pantrixapp.raf.core.designsystem.parts.NoticeStyle
import com.pantrixapp.raf.core.designsystem.shelf.Bay
import com.pantrixapp.raf.core.designsystem.shelf.EmptyBay
import com.pantrixapp.raf.core.designsystem.shelf.Shelf
import com.pantrixapp.raf.core.designsystem.shelf.shelfSpot
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.LoadWeeklyShelf
import com.pantrixapp.raf.domain.Product
import com.pantrixapp.raf.domain.ProductId
import com.pantrixapp.raf.feature.discover.discoverWords
import com.pantrixui.components.container.alert.AlertColors
import com.pantrixui.components.container.alert.AlertTone
import com.pantrixui.components.container.alert.PantrixAlert
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * The week's shelf in one of its forms, with its products or, while they are on their way, without.
 *
 * @param products The products that came, or null while they load.
 */
@Composable
internal fun WeeklyShelfView(
    layout: WeeklyShelfLayout,
    products: List<Product>?,
    onOpen: (ProductId) -> Unit,
    modifier: Modifier = Modifier
) {
    val waiting = discoverWords.current.loading
    val described = if (products == null) Modifier.clearAndSetSemantics { contentDescription = waiting } else Modifier
    Shelf(layout.columns, layout.rowWeights, modifier.fillMaxSize().then(described)) {
        layout.places.forEach { place ->
            // A product that was not among the answers leaves its bay empty.
            val product = products?.firstOrNull { it.id == LoadWeeklyShelf.Picks[place.pick] }
            val bay = Modifier.shelfSpot(place.spot)
            if (product == null) {
                EmptyBay(bay)
            } else {
                Bay(product, place.size, { onOpen(product.id) }, bay, place.tone, place.isNarrow)
            }
        }
    }
}

/** Says that the app ended by itself the last time. */
@Composable
internal fun CrashNotice(onClose: () -> Unit, modifier: Modifier = Modifier) {
    PantrixAlert(
        message = discoverWords.current.crashed,
        modifier = modifier,
        tone = AlertTone.Warning,
        icon = RafIcons.Shield,
        onDismiss = onClose,
        style = NoticeStyle,
        colors = AlertColors(accent = PantrixTheme.colors.warning.color),
        textStyle = type.strongFootnote,
        tagKey = "crashed"
    )
}
