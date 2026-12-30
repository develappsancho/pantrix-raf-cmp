package com.pantrixapp.raf.feature.checkout.pages.checkout.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.pantrixapp.raf.core.designsystem.parts.ChoiceRow
import com.pantrixapp.raf.core.designsystem.parts.IconSquare
import com.pantrixapp.raf.core.designsystem.parts.NoteCard
import com.pantrixapp.raf.core.designsystem.parts.RafField
import com.pantrixapp.raf.core.designsystem.parts.digits
import com.pantrixapp.raf.core.designsystem.parts.text
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.domain.Address
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.AddressDraft.Part
import com.pantrixapp.raf.domain.Bill
import com.pantrixapp.raf.domain.Money
import com.pantrixapp.raf.feature.checkout.checkoutWords
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Action
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.elements.text.TextRole
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * What is said over a step.
 *
 * @param isTight Whether there is little room: the title is smaller, and nothing is said under it.
 */
@Composable
internal fun StepTitle(title: String, words: String? = null, isTight: Boolean = false) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
        PantrixText(title, style = if (isTight) type.title else type.headline, role = TextRole.Heading(level = 2))
        if (words != null && !isTight) {
            PantrixText(words, style = type.body, color = PantrixTheme.colors.textSecondary)
        }
    }
}

/** Where the order goes: one of the addresses, or a new one. */
@Composable
internal fun AddressStep(state: State, onAction: (Action) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        StepTitle(checkoutWords.current.where)
        Column(
            Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
        ) {
            state.book.addresses.forEach { address ->
                ChoiceRow(
                    title = address.name,
                    words = PantrixTheme.strings.digits(address.line),
                    isChosen = address == state.book.chosen,
                    onClick = { onAction(Action.ChooseAddress(address.id)) },
                    tagKey = "address_${address.id}"
                ) { IconSquare(address.kind.icon, isLarge = true) }
            }
        }
        QuietButton(
            checkoutWords.current.newAddress,
            tagKey = "new_address",
            leadingIcon = { PantrixIcon(RafIcons.Plus, contentDescription = null, size = 20.dp) }
        ) { onAction(Action.WriteNewAddress) }
        NoteCard(checkoutWords.current.threeDays, state.bill.shippingWords(), RafIcons.Truck)
    }
}

@Composable
private fun Bill.shippingWords(): String {
    val from = PantrixTheme.strings.number(Bill.FreeFrom.dollars.toInt())
    return if (shipping == Money.Zero) {
        checkoutWords.current.shippingFree(from)
    } else {
        checkoutWords.current.shippingCosts(shipping.text(), from)
    }
}

private val Address.Kind.icon: ImageVector
    get() = when (this) {
        Address.Kind.Home -> RafIcons.Home
        Address.Kind.Work -> RafIcons.Briefcase
        Address.Kind.Other -> RafIcons.Pin
    }

/** An address of the person's own. A real one is not asked for, and no device is asked to fill one in. */
@Composable
internal fun NewAddressStep(state: State, onAction: (Action) -> Unit) {
    val draft = state.address
    val faults = state.toldAddressFaults

    fun fault(part: Part, words: String): String? = words.takeIf { part in faults }

    fun write(changed: AddressDraft) = onAction(Action.SetAddress(changed))
    Column(verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)) {
        StepTitle(checkoutWords.current.newAddress, checkoutWords.current.addressWarning)
        val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
        Column(verticalArrangement = gap) {
            RafField(
                label = checkoutWords.current.addressName,
                value = draft.name,
                onValueChange = { write(draft.copy(name = it)) },
                tagKey = "address_name",
                modifier = Modifier.fillMaxWidth(),
                placeholder = checkoutWords.current.addressNameHint,
                fault = fault(Part.Name, checkoutWords.current.addressNameFault)
            )
            RafField(
                label = checkoutWords.current.addressStreet,
                value = draft.street,
                onValueChange = { write(draft.copy(street = it)) },
                tagKey = "address_street",
                modifier = Modifier.fillMaxWidth(),
                placeholder = checkoutWords.current.addressStreetHint,
                fault = fault(Part.Street, checkoutWords.current.addressStreetFault)
            )
            Row(horizontalArrangement = gap) {
                RafField(
                    label = checkoutWords.current.addressCity,
                    value = draft.city,
                    onValueChange = { write(draft.copy(city = it)) },
                    tagKey = "address_city",
                    modifier = Modifier.weight(1f),
                    placeholder = checkoutWords.current.addressCityHint,
                    fault = fault(Part.City, checkoutWords.current.addressCityFault)
                )
                RafField(
                    label = checkoutWords.current.addressPostcode,
                    value = draft.postcode,
                    onValueChange = { write(draft.copy(postcode = it)) },
                    tagKey = "address_postcode",
                    modifier = Modifier.weight(1f),
                    placeholder = PantrixTheme.strings.digits("00000"),
                    fault = fault(Part.Postcode, checkoutWords.current.addressPostcodeFault),
                    digits = AddressDraft.POSTCODE_LENGTH,
                    isLast = true
                )
            }
        }
    }
}
