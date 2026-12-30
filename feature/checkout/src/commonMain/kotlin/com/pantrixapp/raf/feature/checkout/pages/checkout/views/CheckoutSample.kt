package com.pantrixapp.raf.feature.checkout.pages.checkout.views

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.pantrixapp.raf.domain.AddressBook
import com.pantrixapp.raf.domain.AddressDraft
import com.pantrixapp.raf.domain.CardDraft
import com.pantrixapp.raf.domain.Cart
import com.pantrixapp.raf.domain.TestCard
import com.pantrixapp.raf.domain.sampleBought
import com.pantrixapp.raf.domain.sampleCard
import com.pantrixapp.raf.domain.sampleCart
import com.pantrixapp.raf.domain.sampleDeclinedCard
import com.pantrixapp.raf.domain.sampleHome
import com.pantrixapp.raf.domain.sampleWork
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.State
import com.pantrixapp.raf.feature.checkout.pages.checkout.CheckoutContract.Step

/** Every state the page is drawn in, for its previews and for the pictures its tests keep. */
internal enum class CheckoutSample(val label: String, val state: State) {
    Address("Choosing an address", at(Step.Address)),
    SmallCart(
        "Choosing an address, with shipping to pay",
        at(Step.Address).copy(cart = Cart(sampleCart.lines.takeLast(1)), products = sampleBought.takeLast(1))
    ),
    NewAddress("New address", at(Step.NewAddress)),
    NewAddressWrong(
        "New address, wrong",
        at(Step.NewAddress).copy(
            address = AddressDraft(name = "Summer house", city = "Sampleton", postcode = "341"),
            showsAddressFaults = true
        )
    ),
    Card("Card", at(Step.Card)),
    CardWrong(
        "Card, wrong",
        at(Step.Card).copy(
            card = CardDraft(number = "4000000000", expiry = "0224", code = "1"),
            cardFaults = setOf(
                CardDraft.Fault.NumberIsShort,
                CardDraft.Fault.ExpiryIsPast,
                CardDraft.Fault.CodeIsShort
            ),
            showsCardFaults = true,
            isCardTyped = true
        )
    ),
    RealCard(
        "Card, not a test one",
        at(Step.Card).copy(
            card = TestCard.Ready.copy(number = "4111000011110000"),
            cardFaults = setOf(CardDraft.Fault.NumberIsNoTestCard),
            showsCardFaults = true,
            isCardTyped = true
        )
    ),
    SavedCards(
        "Saved cards",
        at(Step.Card).copy(savedCards = listOf(sampleCard, sampleDeclinedCard), savedCard = sampleCard)
    ),
    Offline("Card, no connection", at(Step.Card).copy(isOffline = true)),
    Paying("Paying", at(Step.Paying)),
    Declined("Turned down", at(Step.Declined).copy(turnedDown = TestCard.Ready)),
    Unanswered("No answer from the bank", at(Step.Unanswered)),
    Leaving("Asked before leaving", at(Step.Card).copy(isCardTyped = true, asksToLeave = true))
}

/** The sample cart on its way to the sample home. */
private fun at(step: Step) = State(
    step = step,
    cart = sampleCart,
    products = sampleBought,
    book = AddressBook(listOf(sampleHome, sampleWork), chosen = sampleHome),
    savedCards = listOf(sampleCard)
)

internal class CheckoutSamples : PreviewParameterProvider<CheckoutSample> {
    override val values = CheckoutSample.entries.asSequence()

    override fun getDisplayName(index: Int): String = CheckoutSample.entries[index].label
}
