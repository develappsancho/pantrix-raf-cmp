package com.pantrixapp.raf.core.designsystem.parts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.subtitle
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.designsystem.words.shopWords
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Money
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What an order costs, in a card of its own.
 *
 * @param foot A button under it.
 */
@Composable
fun BillCard(bill: Bill, modifier: Modifier = Modifier, foot: (@Composable () -> Unit)? = null) {
    ListCard(modifier) {
        Column(
            Modifier.padding(horizontal = PantrixTheme.spacing.xl, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PantrixText(
                shopWords.current.summary,
                style = type.subtitle,
                role = TextRole.Heading(level = 2)
            )
            NamedValue(bill.countText(), bill.subtotal.text())
            NamedValue(shopWords.current.shipping, bill.shippingText())
            PantrixHorizontalDivider()
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                PantrixText(
                    shopWords.current.total,
                    Modifier.weight(1f).alignByBaseline(),
                    style = type.strongBody
                )
                PantrixText(bill.total.text(), Modifier.alignByBaseline(), style = type.title, tagKey = "total")
            }
            foot?.invoke()
        }
    }
}

/** How many things there are: `4 products`. */
@Composable
@ReadOnlyComposable
fun Bill.countText(): String =
    shopWords.current.products(count, PantrixTheme.strings.number(count))

/** What is taken for bringing them, or that nothing is. */
@Composable
@ReadOnlyComposable
fun Bill.shippingText(): String =
    if (shipping == Money.Zero) shopWords.current.free else shipping.text()
